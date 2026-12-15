#!/usr/bin/env bash
# Boots an Android emulator, installs the debug APK, walks the real UI and
# captures screenshots, UI dumps and logcat into $GITHUB_WORKSPACE/artifacts.
set -uo pipefail

SDK="${ANDROID_SDK_ROOT:-/usr/local/lib/android/sdk}"
export ANDROID_SDK_ROOT="$SDK"
export ANDROID_HOME="$SDK"
export PATH="$SDK/cmdline-tools/latest/bin:$SDK/platform-tools:$SDK/emulator:$PATH"

OUT="${GITHUB_WORKSPACE:-$PWD}/artifacts"
mkdir -p "$OUT/shots" "$OUT/ui"
cp /tmp/build.log "$OUT/build.log" 2>/dev/null || true

APK=$(find app/build/outputs/apk/debug -name '*.apk' | head -1)
echo "APK=$APK"
[ -n "$APK" ] || { echo "no apk built"; exit 1; }

pick_image() {
  IMG=""
  for cand in "system-images;android-35;google_apis;x86_64" "system-images;android-34;google_apis;x86_64"; do
    if [ -d "$SDK/$(echo "$cand" | tr ';' '/')" ]; then IMG="$cand"; return 0; fi
  done
  return 1
}
if ! pick_image; then
  echo "no system image yet, installing android-35 google_apis x86_64"
  sdkmanager --install "system-images;android-35;google_apis;x86_64" > /tmp/sdk_img.log 2>&1 || tail -5 /tmp/sdk_img.log
  pick_image || true
fi
echo "IMG=$IMG"
[ -n "$IMG" ] || { echo "no system image installed"; ls "$SDK/system-images" || true; exit 1; }
echo no | avdmanager create avd -n review -k "$IMG" -d pixel_6 --force
echo "avds: $(emulator -list-avds | tr '\n' ' ')"
nohup emulator -avd review -no-window -no-audio -no-boot-anim -no-snapshot -no-metrics \
  -gpu swiftshader_indirect -camera-back none -camera-front none \
  -netdelay none -netspeed full > "$OUT/emulator.log" 2>&1 &
adb start-server
sleep 20
echo "--- emulator.log so far ---"; tail -30 "$OUT/emulator.log" || true
if ! timeout 480 adb wait-for-device; then
  echo "adb wait-for-device TIMED OUT"
  tail -60 "$OUT/emulator.log" || true
  exit 1
fi
BOOTED=0
for _ in $(seq 1 240); do
  if [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; then BOOTED=1; break; fi
  sleep 2
done
if [ "$BOOTED" != "1" ]; then
  echo "emulator did not finish booting"
  tail -60 "$OUT/emulator.log" || true
  exit 1
fi
echo "boot_completed=$(adb shell getprop sys.boot_completed | tr -d '\r')"
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb shell input keyevent 82 || true
adb shell wm size | tee "$OUT/wm_size.txt"
adb shell wm density | tee -a "$OUT/wm_size.txt"
adb install -r "$APK" 2>&1 | tail -3
adb logcat -c

shot() { adb exec-out screencap -p > "$OUT/shots/$1.png"; echo "shot $1 bytes=$(stat -c%s "$OUT/shots/$1.png")"; }
dump() { adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1; adb pull /sdcard/ui.xml "$OUT/ui/$1.xml" > /dev/null 2>&1; }
tap_at() { adb shell input tap "$1" "$2"; echo "tap_at $1 $2"; sleep 1; }

ui_texts() {
  python3 - "$OUT/ui/$1.xml" <<'PY'
import sys
import xml.etree.ElementTree as ET
try:
    root = ET.parse(sys.argv[1]).getroot()
except Exception:
    print('no ui dump'); sys.exit(0)
seen = []
for n in root.iter('node'):
    for k in ('text', 'content-desc'):
        v = (n.get(k) or '').strip()
        if v and v not in seen:
            seen.append(v)
print(' | '.join(seen))
PY
}

tap_text() {
  local pat="$1" xy
  adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
  adb pull /sdcard/ui.xml /tmp/ui.xml > /dev/null 2>&1
  xy=$(python3 - "$pat" <<'PY'
import re, sys
import xml.etree.ElementTree as ET
pat = re.compile(sys.argv[1])
try:
    root = ET.parse('/tmp/ui.xml').getroot()
except Exception:
    sys.exit(0)
for n in root.iter('node'):
    txt = (n.get('text') or '') + '|' + (n.get('content-desc') or '')
    if pat.search(txt):
        m = re.match(r'\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]', n.get('bounds') or '')
        if m:
            x1, y1, x2, y2 = map(int, m.groups())
            print((x1 + x2) // 2, (y1 + y2) // 2)
            break
PY
)
  if [ -z "$xy" ]; then echo "NOMATCH [$pat]"; return 1; fi
  adb shell input tap $xy
  echo "tap_text [$pat] -> $xy"
  sleep 1
  return 0
}

adb shell am start -n com.egyphs.littlepharaoh/.MainActivity
sleep 1
shot 01_splash
sleep 3
shot 02_title; dump 02_title; echo "TEXTS 02: $(ui_texts 02_title)"

tap_text 'ابدأ الطريق|كمّل من البوابة' || tap_at 540 1500
sleep 2
shot 03_story_1; dump 03_story_1; echo "TEXTS 03: $(ui_texts 03_story_1)"

tap_text 'التالي'; sleep 2
shot 04_story_2
tap_text 'التالي'; sleep 2
shot 05_story_3
tap_text 'تخطّي'; sleep 2
shot 06_route_map; dump 06_route_map; echo "TEXTS 06: $(ui_texts 06_route_map)"

tap_text '^1\. ' || tap_text 'أحمر'
sleep 2
shot 07_level_intro; dump 07_level_intro; echo "TEXTS 07: $(ui_texts 07_level_intro)"

tap_text '^ابدأ$'; sleep 2
shot 08_study; dump 08_study; echo "TEXTS 08: $(ui_texts 08_study)"

for _ in $(seq 1 30); do
  adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
  adb pull /sdcard/ui.xml /tmp/ui.xml > /dev/null 2>&1
  if grep -q 'نظرة' /tmp/ui.xml; then break; fi
  sleep 1
done
shot 09_place; dump 09_place; echo "TEXTS 09: $(ui_texts 09_place)"

tap_text 'نظرة'; sleep 1
shot 10_place_peek

SIZE=$(adb shell wm size | tr -d '\r' | awk -F'[: x]+' '{print $2, $3}' | tail -1)
W=$(echo "$SIZE" | cut -d' ' -f1); H=$(echo "$SIZE" | cut -d' ' -f2)
echo "W=$W H=$H"
tap_at $((W / 2)) $((H - 260))
shot 11_tray_tile_tapped
tap_at $((W / 2)) $((H / 2))
shot 12_board_cell_tapped; dump 12_board_cell_tapped; echo "TEXTS 12: $(ui_texts 12_board_cell_tapped)"

tap_text 'الخريطة'; sleep 2
shot 13_back_to_map

tap_text 'الكتاب'; sleep 2
shot 14_book_overlay; dump 14_book_overlay; echo "TEXTS 14: $(ui_texts 14_book_overlay)"
tap_text 'إغلاق'; sleep 1

tap_text 'الإعدادات'; sleep 2
shot 15_settings; dump 15_settings; echo "TEXTS 15: $(ui_texts 15_settings)"
tap_text 'رجوع'; sleep 1

tap_text 'خريطة الحروف'; sleep 2
shot 16_letter_map; dump 16_letter_map; echo "TEXTS 16: $(ui_texts 16_letter_map)"
tap_text 'إغلاق'; sleep 1
shot 17_final

adb logcat -d > "$OUT/logcat.txt" 2>&1
grep -E 'FATAL|AndroidRuntime' "$OUT/logcat.txt" | head -60 || true
adb shell dumpsys activity top > "$OUT/dumpsys_top.txt" 2>&1 || true
ls -l "$OUT/shots"

package com.egyphs.littlepharaoh.data

import com.egyphs.littlepharaoh.R

object ArabicContentPack {

    const val LANGUAGE_CODE = "ar"
    const val DIRECTION = "rtl"
    const val PHARAOH_NAME_DISPLAY = "سنفرو"
    val pharaohNameLetters = listOf("س", "ن", "ف", "ر", "و")

    val alphabet: List<String> = listOf(
        "ا", "ب", "ت", "ج", "ح", "خ", "د", "ر", "ز", "س", "ش",
        "ع", "ف", "ق", "ك", "ل", "م", "ن", "ه", "و", "ي"
    )

    val glyphs: List<GlyphSpec> = listOf(
        GlyphSpec("ا", "𓄿", "U+1313F", "G1", "vulture", "نسر"),
        GlyphSpec("ب", "𓃀", "U+130C0", "D58", "leg and foot", "ساق وقدم"),
        GlyphSpec("ت", "𓏏", "U+133CF", "X1", "loaf of bread", "رغيف خبز"),
        GlyphSpec("ج", "𓎼", "U+133BC", "W11", "jar stand", "قاعدة جرة"),
        GlyphSpec("ح", "𓎛", "U+1339B", "V28", "lamp wick", "فتيلة مصباح"),
        GlyphSpec("خ", "𓐍", "U+1340D", "Aa1", "placenta sign", "علامة الخاء"),
        GlyphSpec("د", "𓂧", "U+130A7", "D46", "hand", "يد"),
        GlyphSpec("ر", "𓂋", "U+1308B", "D21", "mouth", "فم"),
        GlyphSpec("ز", "𓊃", "U+13283", "O34", "door bolt", "مزلاج باب"),
        GlyphSpec("س", "𓋴", "U+132F4", "S29", "folded cloth", "قطعة قماش مطوية"),
        GlyphSpec("ش", "𓈙", "U+13219", "N37", "pool of water", "بركة ماء"),
        GlyphSpec("ع", "𓂝", "U+1309D", "D36", "arm", "ذراع"),
        GlyphSpec("ف", "𓆑", "U+13191", "I9", "horned viper", "حية ذات قرنين"),
        GlyphSpec("ق", "𓈎", "U+1320E", "N29", "hill slope", "منحدر"),
        GlyphSpec("ك", "𓎡", "U+133A1", "V31", "basket", "سلة"),
        GlyphSpec("ل", "𓃭", "U+130ED", "E23", "lion", "أسد"),
        GlyphSpec("م", "𓅓", "U+13153", "G17", "owl", "بومة"),
        GlyphSpec("ن", "𓈖", "U+13216", "N35", "water ripple", "موجة ماء"),
        GlyphSpec("ه", "𓉔", "U+13254", "O4", "reed shelter", "مأوى من قصب"),
        GlyphSpec("و", "𓅱", "U+13171", "G43", "quail chick", "فرخ سمان"),
        GlyphSpec("ي", "𓇌", "U+131CC", "M17A", "double reed", "قصب مضاعف")
    )

    private val glyphByLetter = glyphs.associateBy { it.letter }

    fun glyphFor(letter: String): GlyphSpec? = glyphByLetter[letter]

    fun wordToGlyphs(word: String): List<GlyphSpec> =
        word.mapNotNull { ch -> glyphByLetter[ch.toString()] }

    // Solid colors sampled from the exact Stitch gem sheet (tools/asset_prep/04_sample_colors.py).
    // Per decision D1 (STITCH_ASSET_INTEGRATION_PLAN.md) study circles render solid —
    // the geometric `pattern` field supersedes the old P-10 pattern mandate for circles;
    // programmatic block tiles still draw it until the P4 sprite swap.
    val colours: List<GemPalette> = listOf(
        GemPalette(
            colorId = GemColorId.RED,
            baseHex = 0xFFE84847, // sampled from Stitch ref_3dgemhierarchy (04_sample_colors.py)
            facetLightHex = 0xFFFD878A,
            facetDarkHex = 0xFF960F1D,
            pattern = TilePattern.DOTS4,
            nameAr = "أحمر",
            glyphInkHex = 0xFFF3E9D2
        ),
        GemPalette(
            colorId = GemColorId.BLUE,
            baseHex = 0xFF3F98E6, // sampled from Stitch ref_3dgemhierarchy (04_sample_colors.py)
            facetLightHex = 0xFF82DBFC,
            facetDarkHex = 0xFF133B8D,
            pattern = TilePattern.STRIPES45,
            nameAr = "أزرق",
            glyphInkHex = 0xFFF3E9D2
        ),
        GemPalette(
            colorId = GemColorId.GREEN,
            baseHex = 0xFF60C443, // sampled from Stitch ref_3dgemhierarchy (04_sample_colors.py)
            facetLightHex = 0xFFB4FA7A,
            facetDarkHex = 0xFF136F0F,
            pattern = TilePattern.STRIPES_H,
            nameAr = "أخضر",
            glyphInkHex = 0xFF05262A
        ),
        GemPalette(
            colorId = GemColorId.GOLD,
            baseHex = 0xFFECAF2E, // sampled from Stitch ref_3dgemhierarchy (04_sample_colors.py)
            facetLightHex = 0xFFFEEC6F,
            facetDarkHex = 0xFF984D01,
            pattern = TilePattern.CROSSHATCH,
            nameAr = "عسلي",
            glyphInkHex = 0xFF05262A
        ),
        GemPalette(
            colorId = GemColorId.PURPLE,
            baseHex = 0xFFB251CD, // sampled from Stitch ref_3dgemhierarchy (04_sample_colors.py)
            facetLightHex = 0xFFF89AF6,
            facetDarkHex = 0xFF631271,
            pattern = TilePattern.RINGS,
            nameAr = "بنفسجي",
            glyphInkHex = 0xFFF3E9D2
        ),
        GemPalette(
            colorId = GemColorId.TURQUOISE,
            baseHex = 0xFF35C8D9, // sampled from Stitch ref_3dgemhierarchy (04_sample_colors.py)
            facetLightHex = 0xFF62F6F6,
            facetDarkHex = 0xFF055B69,
            pattern = TilePattern.STRIPES_V,
            nameAr = "فيروزي",
            glyphInkHex = 0xFF05262A
        )
    )

    val connectors: List<String> = listOf(
        "عند", "من", "في", "بـ", "و", "فوق", "تحت", "بعد", "بعدها", "قبل", "بين", "مع"
    )

    const val FULL_ROUTE_TEXT =
        "من سيدة الرجفة، امشِ فوق الرمل. بعدها عند قوية السكاكين، احمل حجراً واجرِ. بعدها عند اللهب، اجتز بحيرة النار. بعدها عند حجاب أوزير، ارفع عينك وشاهد الميزان. وعند المتقدم، اوزن قلبك بالريشة، بعدها انزل. بعدها عند شجاع، اكتب اسمك بالحبر واعبر. بعدها عند الرهبة، اترك الخوف وتوقف. وعند الأفق، ارتقِ الدرجة وترقّب الشروق. بعدها عند عاشق الحرارة، سخّن حلقة التبر بعدها استدر. بعدها عند ساكن الكهف، ادخل شجرة الإشيد في إيونو."

    const val GLYPH_NOTE_AR =
        "الكتابة الهيروغليفية المصرية كانت بتسجّل الصوامت بس، من غير حركات. الرموز اللي في اللعبة مستخدمة كحروف لِلُغز، ومش إعادة بناء لنطق المصري القديم ولا نطق معتمد للغة."

    const val GLYPH_NOTE_EN =
        "Ancient Egyptian hieroglyphs record consonants only; vowels were not written. The signs used in this game stand for letters as a puzzle device. They are not a reconstruction of how ancient Egyptian was pronounced, and they are not an attested pronunciation of the language."

    val gates: List<GateSpec> = listOf(
        GateSpec(
            id = 1,
            nameAr = "سيدة الرجفة",
            nameRealEn = "She who trembles",
            cols = 3,
            rows = 3,
            decoys = 1,
            emblemId = "quake",
            sealGlyph = "𓋴",
            sealLetter = "س",
            sealSlot = 1,
            words = listOf("سيده", "الرجفه", "امش", "الرمل"),
            sentenceDisplay = "من سيدة الرجفة، امشِ فوق الرمل",
            sentenceSegments = listOf("", " سيده الرجفه، امش ", " الرمل"),
            slots = listOf(
                ConnectorSlot(1, "من", listOf("من"), listOf("من", "في", "عند", "فوق")),
                ConnectorSlot(2, "فوق", listOf("فوق", "عند"), listOf("فوق", "تحت", "في", "بعد"))
            ),
            bgDrawableRes = R.drawable.gate_bg_01,
            boardDrawableRes = R.drawable.board_grid_01
        ),
        GateSpec(
            id = 2,
            nameAr = "قوية السكاكين",
            nameRealEn = "Strong of knives",
            cols = 4,
            rows = 4,
            decoys = 1,
            emblemId = "knives",
            sealGlyph = "𓈖",
            sealLetter = "ن",
            sealSlot = 2,
            words = listOf("قويه", "السكاكين", "احمل", "حجرا", "اجر"),
            sentenceDisplay = "بعدها عند قوية السكاكين، احمل حجراً واجرِ",
            sentenceSegments = listOf("", " ", " قويه السكاكين، احمل حجرا ", " اجر"),
            slots = listOf(
                ConnectorSlot(1, "بعدها", listOf("بعدها", "و"), listOf("بعدها", "قبل", "تحت", "مع")),
                ConnectorSlot(2, "عند", listOf("عند"), listOf("عند", "فوق", "تحت", "بعد")),
                ConnectorSlot(3, "و", listOf("و", "بعدها"), listOf("و", "قبل", "تحت", "من"))
            ),
            bgDrawableRes = R.drawable.gate_bg_02,
            boardDrawableRes = R.drawable.board_grid_02
        ),
        GateSpec(
            id = 3,
            nameAr = "اللهب",
            nameRealEn = "The flame",
            cols = 4,
            rows = 4,
            decoys = 2,
            emblemId = "flame",
            sealGlyph = "𓆑",
            sealLetter = "ف",
            sealSlot = 3,
            words = listOf("اللهب", "اجتز", "بحيره", "النار"),
            sentenceDisplay = "بعدها عند اللهب، اجتز بحيرة النار",
            sentenceSegments = listOf("", " ", " اللهب، اجتز بحيره ", " النار"),
            slots = listOf(
                ConnectorSlot(1, "بعدها", listOf("بعدها", "و"), listOf("بعدها", "قبل", "تحت", "بين")),
                ConnectorSlot(2, "عند", listOf("عند"), listOf("عند", "تحت", "بعد", "بين")),
                ConnectorSlot(3, "بـ", listOf("بـ", "من"), listOf("بـ", "قبل", "تحت", "بين"))
            ),
            bgDrawableRes = R.drawable.gate_bg_03,
            boardDrawableRes = R.drawable.board_grid_03
        ),
        GateSpec(
            id = 4,
            nameAr = "حجاب أوزير",
            nameRealEn = "Veil of Osiris",
            cols = 4,
            rows = 4,
            decoys = 2,
            emblemId = "veil",
            sealGlyph = "𓂋",
            sealLetter = "ر",
            sealSlot = 4,
            words = listOf("حجاب", "اوزير", "ارفع", "عينك", "شاهد", "الميزان"),
            sentenceDisplay = "بعدها عند حجاب أوزير، ارفع عينك وشاهد الميزان",
            sentenceSegments = listOf("", " ", " حجاب اوزير، ارفع عينك ", " شاهد الميزان"),
            slots = listOf(
                ConnectorSlot(1, "بعدها", listOf("بعدها", "و"), listOf("بعدها", "قبل", "تحت", "مع")),
                ConnectorSlot(2, "عند", listOf("عند"), listOf("عند", "فوق", "تحت", "بين")),
                ConnectorSlot(3, "و", listOf("و", "بعدها"), listOf("و", "قبل", "تحت", "من"))
            ),
            bgDrawableRes = R.drawable.gate_bg_04,
            boardDrawableRes = R.drawable.board_grid_04
        ),
        GateSpec(
            id = 5,
            nameAr = "المتقدم",
            nameRealEn = "He who advances",
            cols = 4,
            rows = 4,
            decoys = 2,
            emblemId = "advance",
            sealGlyph = "𓅱",
            sealLetter = "و",
            sealSlot = 5,
            words = listOf("المتقدم", "اوزن", "قلبك", "الريشه", "انزل"),
            sentenceDisplay = "وعند المتقدم، اوزن قلبك بالريشة، بعدها انزل",
            sentenceSegments = listOf("", "", " المتقدم، اوزن قلبك ", "الريشه، ", " انزل"),
            slots = listOf(
                ConnectorSlot(1, "و", listOf("و", "بعدها"), listOf("و", "تحت", "بين", "قبل")),
                ConnectorSlot(2, "عند", listOf("عند"), listOf("عند", "تحت", "قبل", "بين")),
                ConnectorSlot(3, "بـ", listOf("بـ"), listOf("بـ", "تحت", "قبل", "بين")),
                ConnectorSlot(4, "بعدها", listOf("بعدها", "و"), listOf("بعدها", "قبل", "تحت", "بين"))
            ),
            bgDrawableRes = R.drawable.gate_bg_05,
            boardDrawableRes = R.drawable.board_grid_05
        ),
        GateSpec(
            id = 6,
            nameAr = "شجاع",
            nameRealEn = "Valiant",
            cols = 4,
            rows = 5,
            decoys = 3,
            emblemId = "valiant",
            sealGlyph = "𓋴",
            sealLetter = "س",
            sealSlot = 6,
            words = listOf("شجاع", "اكتب", "اسمك", "الحبر", "اعبر"),
            sentenceDisplay = "بعدها عند شجاع، اكتب اسمك بالحبر واعبر",
            sentenceSegments = listOf("", " ", " شجاع، اكتب اسمك ", "الحبر ", " اعبر"),
            slots = listOf(
                ConnectorSlot(1, "بعدها", listOf("بعدها", "و"), listOf("بعدها", "قبل", "تحت", "بين")),
                ConnectorSlot(2, "عند", listOf("عند"), listOf("عند", "تحت", "قبل", "بين")),
                ConnectorSlot(3, "بـ", listOf("بـ"), listOf("بـ", "تحت", "قبل", "بين")),
                ConnectorSlot(4, "و", listOf("و", "بعدها"), listOf("و", "تحت", "قبل", "بين"))
            ),
            bgDrawableRes = R.drawable.gate_bg_06,
            boardDrawableRes = R.drawable.board_grid_06
        ),
        GateSpec(
            id = 7,
            nameAr = "الرهبة",
            nameRealEn = "Awe and dread",
            cols = 4,
            rows = 5,
            decoys = 3,
            emblemId = "awe",
            sealGlyph = "𓈖",
            sealLetter = "ن",
            sealSlot = 7,
            words = listOf("الرهبه", "اترك", "الخوف", "توقف"),
            sentenceDisplay = "بعدها عند الرهبة، اترك الخوف وتوقف",
            sentenceSegments = listOf("", " ", " الرهبه، اترك الخوف ", " توقف"),
            slots = listOf(
                ConnectorSlot(1, "بعدها", listOf("بعدها", "و"), listOf("بعدها", "قبل", "تحت", "بين")),
                ConnectorSlot(2, "عند", listOf("عند"), listOf("عند", "فوق", "تحت", "بين")),
                ConnectorSlot(3, "و", listOf("و", "بعدها"), listOf("و", "تحت", "قبل", "من"))
            ),
            bgDrawableRes = R.drawable.gate_bg_07,
            boardDrawableRes = R.drawable.board_grid_07
        ),
        GateSpec(
            id = 8,
            nameAr = "الأفق",
            nameRealEn = "The horizon",
            cols = 4,
            rows = 5,
            decoys = 3,
            emblemId = "horizon",
            sealGlyph = "𓆑",
            sealLetter = "ف",
            sealSlot = 8,
            words = listOf("الافق", "ارتق", "الدرجه", "ترقب", "الشروق"),
            sentenceDisplay = "وعند الأفق، ارتقِ الدرجة وترقّب الشروق",
            sentenceSegments = listOf("", "", " الافق، ارتق الدرجه ", " ترقب الشروق"),
            slots = listOf(
                ConnectorSlot(1, "و", listOf("و", "بعدها"), listOf("و", "تحت", "قبل", "بين")),
                ConnectorSlot(2, "عند", listOf("عند"), listOf("عند", "تحت", "قبل", "بين")),
                ConnectorSlot(3, "و", listOf("و", "بعدها"), listOf("و", "تحت", "قبل", "من"))
            ),
            bgDrawableRes = R.drawable.gate_bg_08,
            boardDrawableRes = R.drawable.board_grid_08
        ),
        GateSpec(
            id = 9,
            nameAr = "عاشق الحرارة",
            nameRealEn = "Lover of heat",
            cols = 5,
            rows = 5,
            decoys = 4,
            emblemId = "heat",
            sealGlyph = "𓂋",
            sealLetter = "ر",
            sealSlot = 9,
            words = listOf("عاشق", "الحراره", "سخن", "حلقه", "التبر", "استدر"),
            sentenceDisplay = "بعدها عند عاشق الحرارة، سخّن حلقة التبر بعدها استدر",
            sentenceSegments = listOf("", " ", " عاشق الحراره، سخن حلقه التبر ", " استدر"),
            slots = listOf(
                ConnectorSlot(1, "بعدها", listOf("بعدها", "و"), listOf("بعدها", "قبل", "تحت", "بين")),
                ConnectorSlot(2, "عند", listOf("عند"), listOf("عند", "تحت", "قبل", "بين")),
                ConnectorSlot(3, "بعدها", listOf("بعدها", "و"), listOf("بعدها", "قبل", "تحت", "من"))
            ),
            bgDrawableRes = R.drawable.gate_bg_09,
            boardDrawableRes = R.drawable.board_grid_09
        ),
        GateSpec(
            id = 10,
            nameAr = "ساكن الكهف",
            nameRealEn = "Dweller of the cavern",
            cols = 5,
            rows = 5,
            decoys = 4,
            emblemId = "cavern",
            sealGlyph = "𓅱",
            sealLetter = "و",
            sealSlot = 10,
            words = listOf("ساكنه", "الكهف", "ادخل", "الشجره", "الاشيد", "ايونو"),
            sentenceDisplay = "بعدها عند ساكن الكهف، ادخل شجرة الإشيد في إيونو",
            sentenceSegments = listOf("", " ", " ساكن الكهف، ادخل شجره الاشيد ", " ايونو"),
            slots = listOf(
                ConnectorSlot(1, "بعدها", listOf("بعدها", "و"), listOf("بعدها", "قبل", "تحت", "بين")),
                ConnectorSlot(2, "عند", listOf("عند"), listOf("عند", "فوق", "تحت", "بين")),
                ConnectorSlot(3, "في", listOf("في", "عند"), listOf("في", "تحت", "قبل", "بعد"))
            ),
            bgDrawableRes = R.drawable.gate_bg_10,
            boardDrawableRes = R.drawable.board_grid_10
        )
    )

    val levels: List<LevelSpec> by lazy {
        var idCounter = 1
        gates.flatMap { gate ->
            gate.words.map { word ->
                val levelId = idCounter++
                val letters = word.map { it.toString() }
                val c = letters.size
                val d = gate.decoys
                val studySec = ScoringEngine.studySeconds(levelId)
                val placeSec = ScoringEngine.placeSeconds(c, d)
                val letterSec = ScoringEngine.letterSeconds(c)
                val maxScore = ScoringEngine.maxLevelScore(c, d)
                LevelSpec(
                    id = levelId,
                    gateId = gate.id,
                    word = word,
                    letters = letters,
                    decoys = d,
                    cols = gate.cols,
                    rows = gate.rows,
                    studySeconds = studySec,
                    placeSeconds = placeSec,
                    letterSeconds = letterSec,
                    maxScore = maxScore
                )
            }
        }
    }

    fun gateById(gateId: Int): GateSpec = gates.first { it.id == gateId }

    fun levelById(levelId: Int): LevelSpec = levels.first { it.id == levelId }

    fun levelsForGate(gateId: Int): List<LevelSpec> = levels.filter { it.gateId == gateId }

    val copy: Map<String, String> = mapOf(
        "splash.credit" to "من Egyphs",
        "app.title" to "الفرعون الصغير",
        "splash.loading" to "جاري فتح البوابات...",
        "title.start" to "ابدأ الطريق",
        "title.continue" to "كمّل من البوابة {n}",
        "title.map" to "خريطة الحروف",
        "title.about" to "عن اللعبة",
        "story.1" to "كان فرعون شاب بيحكم مصر، وتحت إيده كبير الكهنة. الكهنة كان معاهم الكتاب، والفرعون كان معاه التاج.",
        "story.2" to "كبير الكهنة مقدرش يقتله، فمحا اسمه. وفي مصر، اللي يتشال اسمه يتشال من العالم. الاسم كان متلفّف على حلقة الشن، والحلقة ضفيرتين، فالاسم اتقسم عشرة أختام على عشر بوابات.",
        "story.3" to "رجع طفل، من غير اسم. الطريق عنده عشر بوابات لحد شجرة الإشيد في إيونو، وهناك بس الاسم يتكتب تاني.",
        "story.next" to "التالي",
        "story.skip" to "تخطّي",
        "level.intro.start" to "ابدأ",
        "level.study.hint" to "احفظ اللون والمكان",
        "level.place.hint" to "حرّك البلاطة اللي لونها زي الخانة",
        "level.peek" to "نظرة",
        "level.peek.used" to "النظرة استخدمت",
        "level.wrong" to "مش المكان ده",
        "level.fail.time" to "الوقت خلص، الخيط اتقطع",
        "level.fail.mistakes" to "تلات غلطات، الخيط اتقطع",
        "letters.title" to "خريطة الحروف",
        "letters.pick" to "اختار حرف كل رمز",
        "letters.wrong" to "الحرف مش ده",
        "letters.note" to "الرموز دي حروف للغز، مش نطق مصري قديم",
        "word.title" to "رتّب الكلمة",
        "word.done" to "الكلمة اتحفظت",
        "gate.title" to "بوابة {name}",
        "gate.slots" to "سدّ الفراغات",
        "gate.wrong.read" to "الجملة اتقرت غلط: الطريق وقف هنا",
        "gate.lamp.out" to "لمبة طفت",
        "gate.reset" to "الوصل رجع من الأول، كلماتك معاك",
        "gate.open" to "البوابة اتفتحت",
        "gate.seal" to "ختم البوابة",
        "map.title" to "الطريق",
        "map.broken" to "الطريق مكسور عند بوابة {name}",
        "map.reveal" to "شجرة الإشيد ظهرت",
        "book.words" to "الكلمات",
        "book.seals" to "الأختام",
        "book.route" to "الطريق",
        "name.title" to "باب الاسم",
        "name.slot" to "خانة {n}",
        "name.wrong" to "الختم مش في مكانه",
        "name.strands" to "الضفيرتين اتطابقوا",
        "ring.title" to "الخاتم",
        "ring.letter" to "اكتب حرف الاسم",
        "ring.light.out" to "نور طفى",
        "ring.restart" to "الخاتم رجع من الأول، حروفك المقفولة معاك",
        "ring.close" to "الحلقة اتقفلت",
        "ending.line" to "رجع لجسده",
        "fail.retry" to "جرّب تاني",
        "fail.blessing" to "بركة الفرعون +٣٠ ثانية",
        "fail.reward.wait" to "مش متاح دلوقتي",
        "settings.sound" to "الصوت",
        "settings.music" to "الموسيقى",
        "settings.motion" to "قلّل الحركة",
        "settings.lang" to "اللغة",
        "settings.lang.soon" to "الإنجليزي جاي بعد كده",
        "save.newer" to "التقدم ده من نسخة أحدث من اللعبة",
        "save.corrupt" to "مفيش تقدم محفوظ، هنبدأ من الأول",
        "queen.help" to "ساعدني",
        "queen.alone" to "هكمّل لوحدي",
        "queen.cost.level" to "هتخسر نجمة النهارده",
        "queen.cost.lamp" to "لمبة هتفضل طافية",
        "queen.intro" to "يا ابني، أنا معاك. الطريق طويل بس إنت بتعرف تقراه.",
        "queen.place" to "الخانة دي فيها حاجة",
        "queen.place.idle" to "بص حواليك، فيه خانة مستنياك",
        "queen.letters" to "الرمز ده بيقول حرف واحد",
        "queen.word" to "الكلمة بتبدأ بالحرف ده",
        "queen.gate" to "الوصل التالت مش مظبوط",
        "queen.name" to "الختم ده بتاع خانته",
        "queen.ring" to "الحرف ده من اسمك",
        "queen.place2" to "الخانة دي كان فيها الدايرة دي",
        "queen.letters2" to "بص على الحروف دي مرة واحدة",
        "queen.word2" to "الترتيب هو ده",
        "queen.budget" to "فاضل لك {n} مساعدة في البوابة دي",
        "queen.cost.star2" to "هتخسر النجمة التالتة",
        "queen.cost.star1" to "هتخسر النجمة التالتة والتانية",
        "queen.cost.points" to "هتخسر {n} درجة",
        "queen.leave" to "أنا هنا لو احتجتني",
        "credits.body" to "لعبة من Egyphs Entertainment",
        "credits.glyphs" to "الرموز من يونيكود ١٨ وجاردنر وليدن",
        "credits.note" to "الترميز ده تبسيط للعب، مش نطق مصري قديم معتمد"
    )

    fun text(key: String, n: Int? = null, name: String? = null): String {
        var raw = copy[key] ?: key
        if (n != null) {
            raw = raw.replace("{n}", n.toString())
        }
        if (name != null) {
            raw = raw.replace("{name}", name)
        }
        return raw
    }
}

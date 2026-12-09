package com.example.data

object CurriculumCatalog {

    val supportedClasses: List<Int> = (6..12).toList()

    val defaultBoards: List<String> = listOf(
        "NCERT",
        "CBSE",
        "Bihar Board",
        "ICSE / State Board"
    )

    val subjects: List<CurriculumSubject> = listOf(
        CurriculumSubject(
            id = "math",
            name = "Mathematics",
            hindiName = "गणित",
            group = SubjectGroup.MATHEMATICS,
            tagline = "Number Systems • Algebra • Geometry • Trigonometry • Mensuration • Statistics & Probability",
            chapters = listOf(
                CurriculumChapter(
                    id = "math_number_systems",
                    subjectId = "math",
                    classRange = 6..10,
                    title = "Number Systems & Arithmetic",
                    hindiTitle = "संख्या पद्धति एवं अंकगणित",
                    overview = "Whole numbers, integers, rational & irrational numbers, Euclid's division, LCM/HCF, percentages, ratio & proportion.",
                    topics = listOf(
                        ChapterTopic(
                            id = "ns_real",
                            title = "Real, Rational & Irrational Numbers",
                            hindiTitle = "वास्तविक, परिमेय एवं अपरिमेय संख्याएँ",
                            summary = "Properties of integers, terminating and non-terminating decimals, laws of exponents, and Fundamental Theorem of Arithmetic.",
                            formulas = listOf(
                                "HCF(a, b) × LCM(a, b) = a × b",
                                "a^m × a^n = a^(m+n)",
                                "(a^m)^n = a^(mn)",
                                "Simple Interest = (P × R × T) / 100",
                                "Compound Amount A = P(1 + R/100)^n"
                            ),
                            vocabulary = listOf(
                                "Prime Number" to "अभाज्य संख्या",
                                "Rational Number" to "परिमेय संख्या",
                                "Denominator" to "हर",
                                "Numerator" to "अंश"
                            )
                        )
                    )
                ),
                CurriculumChapter(
                    id = "math_algebra",
                    subjectId = "math",
                    classRange = 6..12,
                    title = "Algebra & Equations",
                    hindiTitle = "बीजगणित एवं समीकरण",
                    overview = "Algebraic identities, polynomials, linear equations in two variables, quadratic equations, and arithmetic progressions.",
                    topics = listOf(
                        ChapterTopic(
                            id = "alg_quad",
                            title = "Polynomials & Quadratic Equations",
                            hindiTitle = "बहुपद एवं द्विघात समीकरण",
                            summary = "Factoring polynomials, discriminant analysis (D = b² - 4ac), nature of roots, and algebraic identities.",
                            formulas = listOf(
                                "(a + b)² = a² + 2ab + b²",
                                "(a - b)² = a² - 2ab + b²",
                                "a² - b² = (a - b)(a + b)",
                                "Quadratic Root: x = (-b ± √(b² - 4ac)) / 2a",
                                "AP nth term: a_n = a + (n - 1)d",
                                "AP Sum: S_n = (n/2)[2a + (n - 1)d]"
                            ),
                            vocabulary = listOf(
                                "Coefficient" to "गुणांक",
                                "Discriminant" to "विविक्तकर",
                                "Variable" to "चर"
                            )
                        )
                    )
                ),
                CurriculumChapter(
                    id = "math_geometry",
                    subjectId = "math",
                    classRange = 6..12,
                    title = "Geometry & Coordinate Plane",
                    hindiTitle = "ज्यामिति एवं निर्देशांक ज्यामिति",
                    overview = "Lines, angles, triangles, congruence, Pythagoras theorem, circles, tangents, and distance/section formulas.",
                    topics = listOf(
                        ChapterTopic(
                            id = "geo_triangles",
                            title = "Triangles, Circles & Coordinate Geometry",
                            hindiTitle = "त्रिभुज, वृत्त एवं निर्देशांक ज्यामिति",
                            summary = "Angle sum property, similarity criteria (AAA, SAS, SSS), tangent perpendicularity, and Euclidean distance.",
                            formulas = listOf(
                                "Pythagoras: Hypotenuse² = Base² + Perpendicular²",
                                "Distance = √((x₂ - x₁)² + (y₂ - y₁)²)",
                                "Midpoint = ((x₁ + x₂)/2, (y₁ + y₂)/2)",
                                "Slope m = (y₂ - y₁) / (x₂ - x₁)"
                            ),
                            vocabulary = listOf(
                                "Tangent" to "स्पर्श रेखा",
                                "Perpendicular" to "लम्ब",
                                "Congruent" to "सर्वांगसम"
                            )
                        )
                    )
                ),
                CurriculumChapter(
                    id = "math_trigonometry",
                    subjectId = "math",
                    classRange = 10..12,
                    title = "Trigonometry & Identities",
                    hindiTitle = "त्रिकोणमिति एवं सर्वसमिकाएँ",
                    overview = "Trigonometric ratios of acute angles, standard values (0°–90°), fundamental identities, and heights & distances.",
                    topics = listOf(
                        ChapterTopic(
                            id = "trig_ratios",
                            title = "Ratios, Identities & Heights-Distances",
                            hindiTitle = "त्रिकोणमितीय अनुपात एवं ऊँचाई-दूरी",
                            summary = "sin θ, cos θ, tan θ definitions on right triangles, angle of elevation/depression, and reciprocal relations.",
                            formulas = listOf(
                                "sin²θ + cos²θ = 1",
                                "1 + tan²θ = sec²θ",
                                "1 + cot²θ = cosec²θ",
                                "tan θ = sin θ / cos θ",
                                "sin(90° - θ) = cos θ"
                            ),
                            vocabulary = listOf(
                                "Angle of Elevation" to "उन्नयन कोण",
                                "Hypotenuse" to "कर्ण",
                                "Identity" to "सर्वसमिका"
                            )
                        )
                    )
                ),
                CurriculumChapter(
                    id = "math_mensuration",
                    subjectId = "math",
                    classRange = 6..12,
                    title = "Mensuration (Area & Volume)",
                    hindiTitle = "क्षेत्रमिति (क्षेत्रफल एवं आयतन)",
                    overview = "Perimeter, area of triangles/circles/sectors, surface area and volume of cubes, cuboids, cylinders, cones, and spheres.",
                    topics = listOf(
                        ChapterTopic(
                            id = "mens_solids",
                            title = "2D Areas & 3D Surface Volumes",
                            hindiTitle = "समतल क्षेत्रफल एवं ठोस आयतन",
                            summary = "Formulas for cylinder, cone, sphere, hemisphere, sector area, and Heron's formula.",
                            formulas = listOf(
                                "Circle Area = πr², Circumference = 2πr",
                                "Cylinder Volume = πr²h, CSA = 2πrh",
                                "Cone Volume = (1/3)πr²h, CSA = πrl",
                                "Sphere Volume = (4/3)πr³, Surface = 4πr²",
                                "Heron's Area = √(s(s-a)(s-b)(s-c))"
                            ),
                            vocabulary = listOf(
                                "Radius" to "त्रिज्या",
                                "Volume" to "आयतन",
                                "Surface Area" to "पृष्ठीय क्षेत्रफल"
                            )
                        )
                    )
                ),
                CurriculumChapter(
                    id = "math_stats_prob",
                    subjectId = "math",
                    classRange = 6..12,
                    title = "Statistics & Probability",
                    hindiTitle = "सांख्यिकी एवं प्रायिकता",
                    overview = "Mean, median, mode of grouped/ungrouped data, variance, and classical probability.",
                    topics = listOf(
                        ChapterTopic(
                            id = "stat_central",
                            title = "Central Tendency & Event Probability",
                            hindiTitle = "केंद्रीय प्रवृत्ति एवं प्रायिकता",
                            summary = "Computing mean, median, empirical mode relation, and P(E) + P(not E) = 1.",
                            formulas = listOf(
                                "Mean x̄ = Σ(fᵢxᵢ) / Σfᵢ",
                                "3 Median = Mode + 2 Mean",
                                "P(E) = Favourable Outcomes / Total Outcomes",
                                "0 ≤ P(E) ≤ 1"
                            ),
                            vocabulary = listOf(
                                "Median" to "माध्यिका",
                                "Mode" to "बहुलक",
                                "Probability" to "प्रायिकता"
                            )
                        )
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "physics",
            name = "Physics (Science)",
            hindiName = "भौतिक विज्ञान",
            group = SubjectGroup.SCIENCE,
            tagline = "Motion • Force • Light Optics • Electricity • Magnetism • Energy",
            chapters = listOf(
                CurriculumChapter(
                    id = "phy_motion_laws",
                    subjectId = "physics",
                    classRange = 6..12,
                    title = "Motion, Force & Newton's Laws",
                    hindiTitle = "गति, बल एवं न्यूटन के नियम",
                    overview = "Speed, velocity, acceleration, equations of uniformly accelerated motion, inertia, momentum, and gravitation.",
                    topics = listOf(
                        ChapterTopic(
                            id = "phy_kinematics",
                            title = "Equations of Motion & Force",
                            hindiTitle = "गति के समीकरण एवं बल",
                            summary = "Kinematics equations, F = ma, conservation of linear momentum, and work-energy theorem.",
                            formulas = listOf(
                                "v = u + at",
                                "s = ut + ½at²",
                                "v² - u² = 2as",
                                "F = m × a",
                                "Kinetic Energy KE = ½mv²",
                                "Potential Energy PE = mgh"
                            ),
                            vocabulary = listOf(
                                "Acceleration" to "त्वरण",
                                "Momentum" to "संवेग",
                                "Inertia" to "जड़त्व"
                            )
                        )
                    )
                ),
                CurriculumChapter(
                    id = "phy_electricity_optics",
                    subjectId = "physics",
                    classRange = 7..12,
                    title = "Electricity & Light Optics",
                    hindiTitle = "विद्युत एवं प्रकाशिकी",
                    overview = "Ohm's Law, series/parallel resistors, electric power, mirror & lens formulas, and refraction.",
                    topics = listOf(
                        ChapterTopic(
                            id = "phy_ohm_lens",
                            title = "Ohm's Law, Circuits & Lenses",
                            hindiTitle = "ओम का नियम, परिपथ एवं लेंस",
                            summary = "Voltage-current proportionality, Joule's heating, focal length, and magnification.",
                            formulas = listOf(
                                "V = I × R",
                                "P = V × I = I²R",
                                "Series: R_eq = R₁ + R₂",
                                "Mirror: 1/f = 1/v + 1/u",
                                "Lens: 1/f = 1/v - 1/u"
                            ),
                            vocabulary = listOf(
                                "Resistance" to "प्रतिरोध",
                                "Refraction" to "अपवर्तन",
                                "Focal Length" to "फोकस दूरी"
                            )
                        )
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "chemistry",
            name = "Chemistry (Science)",
            hindiName = "रसायन विज्ञान",
            group = SubjectGroup.SCIENCE,
            tagline = "Atoms & Molecules • Chemical Reactions • Acids, Bases & Salts • Periodic Table",
            chapters = listOf(
                CurriculumChapter(
                    id = "chem_reactions",
                    subjectId = "chemistry",
                    classRange = 6..12,
                    title = "Chemical Reactions, Acids & Mole Concept",
                    hindiTitle = "रासायनिक अभिक्रियाएँ, अम्ल एवं मोल अवधारणा",
                    overview = "Balancing chemical equations, redox reactions, pH scale, mole calculations, and carbon bonding.",
                    topics = listOf(
                        ChapterTopic(
                            id = "chem_mole_ph",
                            title = "Mole Concept, pH Scale & Gas Laws",
                            hindiTitle = "मोल अवधारणा एवं pH मान",
                            summary = "Avogadro constant, molar mass, neutral pH = 7, and ideal gas relation.",
                            formulas = listOf(
                                "n (moles) = Given Mass / Molar Mass",
                                "N_A = 6.022 × 10²³ particles/mol",
                                "pH = -log₁₀[H⁺]",
                                "PV = nRT"
                            ),
                            vocabulary = listOf(
                                "Catalyst" to "उत्प्रेरक",
                                "Oxidation" to "ऑक्सीकरण",
                                "Valency" to "संयोजकता"
                            )
                        )
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "biology",
            name = "Biology & Env. Science",
            hindiName = "जीव विज्ञान एवं पर्यावरण",
            group = SubjectGroup.SCIENCE,
            tagline = "Cell Biology • Life Processes • Genetics • Ecosystems • Environment",
            chapters = listOf(
                CurriculumChapter(
                    id = "bio_life",
                    subjectId = "biology",
                    classRange = 6..12,
                    title = "Cell Structure, Life Processes & Ecology",
                    hindiTitle = "कोशिका संरचना, जैव प्रक्रम एवं पारिस्थितिकी",
                    overview = "Prokaryotic vs eukaryotic cells, photosynthesis, respiration, nervous system, heredity, and food chains.",
                    topics = listOf(
                        ChapterTopic(
                            id = "bio_photo",
                            title = "Photosynthesis, Cell Organelles & Heredity",
                            hindiTitle = "प्रकाश संश्लेषण, कोशिकांग एवं आनुवंशिकता",
                            summary = "6CO₂ + 6H₂O → C₆H₁₂O₆ + 6O₂; mitochondria ATP synthesis; Mendel's laws of inheritance.",
                            formulas = listOf(
                                "Photosynthesis: 6CO₂ + 12H₂O → C₆H₁₂O₆ + 6O₂ + 6H₂O",
                                "Aerobic Respiration: C₆H₁₂O₆ + 6O₂ → 6CO₂ + 6H₂O + Energy (ATP)"
                            ),
                            vocabulary = listOf(
                                "Photosynthesis" to "प्रकाश संश्लेषण",
                                "Chromosome" to "गुणसूत्र",
                                "Ecosystem" to "पारिस्थितिकी तंत्र"
                            )
                        )
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "social_science",
            name = "Social Science",
            hindiName = "सामाजिक विज्ञान",
            group = SubjectGroup.SOCIAL_SCIENCE,
            tagline = "History • Geography • Political Science • Civics • Economics",
            chapters = listOf(
                CurriculumChapter(
                    id = "sst_history_civics",
                    subjectId = "social_science",
                    classRange = 6..12,
                    title = "History, Civics & Constitution",
                    hindiTitle = "इतिहास, नागरिक शास्त्र एवं संविधान",
                    overview = "Ancient to modern Indian history, freedom movement, democratic institutions, fundamental rights, and federalism.",
                    topics = listOf(
                        ChapterTopic(
                            id = "sst_constitution",
                            title = "Indian Constitution, Democracy & Modern History",
                            hindiTitle = "भारतीय संविधान, लोकतंत्र एवं आधुनिक इतिहास",
                            summary = "Preamble principles, Fundamental Rights & Duties, Parliament structure, and key historical milestones.",
                            vocabulary = listOf(
                                "Constitution" to "संविधान",
                                "Sovereignty" to "संप्रभुता",
                                "Democracy" to "लोकतंत्र"
                            )
                        )
                    )
                ),
                CurriculumChapter(
                    id = "sst_geo_econ",
                    subjectId = "social_science",
                    classRange = 6..12,
                    title = "Geography & Economics",
                    hindiTitle = "भूगोल एवं अर्थशास्त्र",
                    overview = "Resources, climate, rivers & agriculture of India, GDP, banking, and sustainable development.",
                    topics = listOf(
                        ChapterTopic(
                            id = "sst_gdp",
                            title = "Resources, Monsoon & Economic Sectors",
                            hindiTitle = "संसाधन, मानसून एवं आर्थिक क्षेत्र",
                            summary = "Primary, secondary, tertiary sectors, soil types, and national income fundamentals.",
                            formulas = listOf(
                                "Per Capita Income = Total National Income / Total Population"
                            ),
                            vocabulary = listOf(
                                "Inflation" to "मुद्रास्फीति",
                                "Sustainable Development" to "सतत विकास"
                            )
                        )
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "hindi",
            name = "Hindi (हिन्दी)",
            hindiName = "हिन्दी व्याकरण एवं साहित्य",
            group = SubjectGroup.LANGUAGES,
            tagline = "व्याकरण • संधि • समास • अलंकार • अनुवाद • लेखन कौशल",
            chapters = listOf(
                CurriculumChapter(
                    id = "hi_vyakaran",
                    subjectId = "hindi",
                    classRange = 6..12,
                    title = "हिन्दी व्याकरण एवं लेखन कौशल",
                    hindiTitle = "संधि, समास, रस, छंद, अलंकार एवं पत्र लेखन",
                    overview = "स्वर/व्यंजन संधि, समास के भेद, उपसर्ग-प्रत्यय, मुहावरे, निबंध एवं औपचारिक/अनौपचारिक पत्र।",
                    topics = listOf(
                        ChapterTopic(
                            id = "hi_sandhi_samas",
                            title = "संधि, समास एवं अलंकार",
                            hindiTitle = "Sandhi, Samas & Figures of Speech",
                            summary = "दो वर्णों के मेल से उत्पन्न विकार को संधि कहते हैं; शब्दों के संक्षिप्तीकरण को समास कहते हैं।",
                            vocabulary = listOf(
                                "संधि (Sandhi)" to "दो वर्णों का मेल",
                                "समास (Compound)" to "दो या अधिक शब्दों का संक्षेप",
                                "अलंकार (Figure of Speech)" to "काव्य की शोभा बढ़ाने वाले तत्व"
                            )
                        )
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "english",
            name = "English",
            hindiName = "अंग्रेज़ी व्याकरण एवं साहित्य",
            group = SubjectGroup.LANGUAGES,
            tagline = "Grammar • Tenses • Active-Passive • Narration • Translation • Writing Skills",
            chapters = listOf(
                CurriculumChapter(
                    id = "en_grammar",
                    subjectId = "english",
                    classRange = 6..12,
                    title = "English Grammar, Translation & Composition",
                    hindiTitle = "अंग्रेज़ी व्याकरण, अनुवाद एवं लेखन",
                    overview = "Tenses, Modals, Active & Passive Voice, Direct-Indirect Narration, Clauses, and Essay/Letter Writing.",
                    topics = listOf(
                        ChapterTopic(
                            id = "en_tenses_voice",
                            title = "Tenses, Active-Passive Voice & Narration",
                            hindiTitle = "काल, वाच्य एवं कथन परिवर्तन",
                            summary = "12 tense structures, object-subject inversion in passive voice, and reported speech rules.",
                            formulas = listOf(
                                "Simple Present: Subject + V₁(s/es) + Object",
                                "Present Perfect: Subject + has/have + V₃ + Object",
                                "Passive: Object + be-form + V₃ + by + Subject"
                            ),
                            vocabulary = listOf(
                                "Clause" to "उपवाक्य",
                                "Preposition" to "संबंधबोधक अव्यय",
                                "Synonym" to "पर्यायवाची"
                            )
                        )
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "sanskrit",
            name = "Sanskrit (संस्कृतम्)",
            hindiName = "संस्कृत व्याकरणम् एवं साहित्यम्",
            group = SubjectGroup.LANGUAGES,
            tagline = "शब्दरूप • धातुरूप • लकार • सन्धि • समास • अनुवादः",
            chapters = listOf(
                CurriculumChapter(
                    id = "sa_grammar",
                    subjectId = "sanskrit",
                    classRange = 6..12,
                    title = "संस्कृत व्याकरणम् एवं अनुवादः",
                    hindiTitle = "लकार, विभक्ति, सन्धि एवं संस्कृत अनुवाद",
                    overview = "लट्-लृट्-लङ् लकार, बालक-लता-फल शब्दरूपाणि, कारक विभक्तियाँ एवं सरल संस्कृत अनुवाद।",
                    topics = listOf(
                        ChapterTopic(
                            id = "sa_lakara",
                            title = "लकार एवं विभक्ति परिचयः",
                            hindiTitle = "Tenses (Lakara) & Case Endings (Vibhakti)",
                            summary = "पठ् धातु (लट् लकारः - पठति, पठतः, पठन्ति) तथा प्रथमा से सप्तमी विभक्ति प्रयोग।",
                            vocabulary = listOf(
                                "लट् लकारः" to "वर्तमान काल (Present Tense)",
                                "लृट् लकारः" to "भविष्यत् काल (Future Tense)",
                                "लङ् लकारः" to "भूतकाल (Past Tense)"
                            )
                        )
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "computer_science",
            name = "Computer Science & IT",
            hindiName = "कंप्यूटर विज्ञान एवं सूचना प्रौद्योगिकी",
            group = SubjectGroup.OTHER,
            tagline = "Binary Logic • Python/SQL • Networking • Cybersecurity • AI Basics",
            chapters = listOf(
                CurriculumChapter(
                    id = "cs_foundations",
                    subjectId = "computer_science",
                    classRange = 6..12,
                    title = "Programming, Data Structures & Networking",
                    hindiTitle = "प्रोग्रामिंग, डेटा संरचना एवं नेटवर्किंग",
                    overview = "Number conversions (Binary/Decimal/Hex), Boolean algebra, Python fundamentals, SQL queries, and OSI layers.",
                    topics = listOf(
                        ChapterTopic(
                            id = "cs_binary_python",
                            title = "Binary Logic, Python & SQL",
                            hindiTitle = "बाइनरी तर्क, पायथन एवं SQL",
                            summary = "Logic gates (AND, OR, NOT, XOR), loops & functions, and SELECT/WHERE relational queries.",
                            formulas = listOf(
                                "1 Byte = 8 Bits; 1 KB = 1024 Bytes",
                                "De Morgan: !(A && B) = !A || !B"
                            ),
                            vocabulary = listOf(
                                "Algorithm" to "कलन विधि",
                                "Compiler" to "संकलक"
                            )
                        )
                    )
                )
            )
        ),
        CurriculumSubject(
            id = "gk_reasoning",
            name = "GK, Current Affairs & Reasoning",
            hindiName = "सामान्य ज्ञान एवं तर्कशक्ति",
            group = SubjectGroup.OTHER,
            tagline = "Logical Reasoning • Verbal/Non-Verbal • Indian Polity GK • Science Facts",
            chapters = listOf(
                CurriculumChapter(
                    id = "gk_aptitude",
                    subjectId = "gk_reasoning",
                    classRange = 6..12,
                    title = "Logical Reasoning & General Awareness",
                    hindiTitle = "तार्किक क्षमता एवं सामान्य जागरूकता",
                    overview = "Number series, coding-decoding, syllogisms, Indian heritage, scientific discoveries, and analytical puzzles.",
                    topics = listOf(
                        ChapterTopic(
                            id = "gk_series",
                            title = "Series, Coding-Decoding & Core GK",
                            hindiTitle = "श्रृंखला, कूटलेखन एवं सामान्य ज्ञान",
                            summary = "Pattern recognition in numeric/alphabetic series, direction sense, and foundational Indian & world awareness.",
                            vocabulary = listOf(
                                "Analogy" to "साद्रश्य",
                                "Syllogism" to "न्याय निगमन"
                            )
                        )
                    )
                )
            )
        )
    )

    fun subjectsForClass(classLevel: Int): List<CurriculumSubject> =
        subjects.filter { classLevel in it.supportedClasses }

    fun findSubjectById(id: String): CurriculumSubject? =
        subjects.find { it.id == id }
}

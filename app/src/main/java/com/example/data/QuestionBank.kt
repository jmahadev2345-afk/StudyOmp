package com.example.data

object QuestionBank {

    val allQuestions: List<PracticeQuestion> = listOf(
        PracticeQuestion(
            id = "q_math_1",
            subjectName = "Mathematics",
            chapterTitle = "Algebra & Equations",
            topicTitle = "Quadratic Equations",
            questionType = QuestionType.MCQ,
            difficulty = DifficultyLevel.MEDIUM,
            prompt = "For the quadratic equation 2x² - 4x + 3 = 0, what is the discriminant D and nature of roots?",
            hindiPrompt = "द्विघात समीकरण 2x² - 4x + 3 = 0 का विविक्तकर D और मूलों की प्रकृति क्या है?",
            options = listOf(
                "D = -8, No real roots",
                "D = 8, Two distinct real roots",
                "D = 0, Two equal real roots",
                "D = 16, Two distinct real roots"
            ),
            correctAnswer = "D = -8, No real roots",
            explanation = "D = b² - 4ac = (-4)² - 4(2)(3) = 16 - 24 = -8 < 0, hence no real roots.",
            solutionSteps = listOf(
                "Compare with ax² + bx + c = 0: a = 2, b = -4, c = 3",
                "Apply D = b² - 4ac = (-4)² - 4 × 2 × 3",
                "D = 16 - 24 = -8",
                "Since D < 0, the equation has no real roots."
            )
        ),
        PracticeQuestion(
            id = "q_math_2",
            subjectName = "Mathematics",
            chapterTitle = "Trigonometry & Identities",
            topicTitle = "Ratios & Identities",
            questionType = QuestionType.FORMULA_BASED,
            difficulty = DifficultyLevel.EASY,
            prompt = "Evaluate: 9 sec²θ - 9 tan²θ",
            hindiPrompt = "मान ज्ञात कीजिए: 9 sec²θ - 9 tan²θ",
            options = listOf("1", "9", "8", "0"),
            correctAnswer = "9",
            explanation = "Factor out 9: 9(sec²θ - tan²θ). Using identity 1 + tan²θ = sec²θ, sec²θ - tan²θ = 1. So 9 × 1 = 9.",
            solutionSteps = listOf(
                "Take 9 common: 9(sec²θ - tan²θ)",
                "Apply identity sec²θ - tan²θ = 1",
                "Result = 9 × 1 = 9"
            )
        ),
        PracticeQuestion(
            id = "q_math_3",
            subjectName = "Mathematics",
            chapterTitle = "Mensuration (Area & Volume)",
            topicTitle = "2D Areas & 3D Surface Volumes",
            questionType = QuestionType.DIAGRAM_BASED,
            difficulty = DifficultyLevel.MEDIUM,
            prompt = "A right circular cylinder shown has radius r = 7 cm and height h = 10 cm. Find its Curved Surface Area (use π = 22/7).",
            hindiPrompt = "दिए गए बेलन की त्रिज्या r = 7 सेमी और ऊँचाई h = 10 सेमी है। इसका वक्र पृष्ठीय क्षेत्रफल ज्ञात करें।",
            diagramHint = "CYLINDER",
            options = listOf("440 cm²", "1540 cm²", "220 cm²", "748 cm²"),
            correctAnswer = "440 cm²",
            explanation = "CSA of a cylinder = 2πrh = 2 × (22/7) × 7 × 10 = 440 cm².",
            solutionSteps = listOf(
                "Formula: CSA = 2πrh",
                "Substitute r = 7 cm, h = 10 cm, π = 22/7",
                "CSA = 2 × (22/7) × 7 × 10 = 44 × 10 = 440 cm²"
            )
        ),
        PracticeQuestion(
            id = "q_math_4",
            subjectName = "Mathematics",
            chapterTitle = "Geometry & Coordinate Plane",
            topicTitle = "Triangles & Circles",
            questionType = QuestionType.FILL_BLANKS,
            difficulty = DifficultyLevel.EASY,
            prompt = "The tangent at any point of a circle is ________ to the radius through the point of contact.",
            hindiPrompt = "वृत्त के किसी बिंदु पर स्पर्श रेखा स्पर्श बिंदु से जाने वाली त्रिज्या पर ________ होती है।",
            correctAnswer = "perpendicular",
            explanation = "By Circle Theorem, a tangent line meets the radius at the point of contact at 90°, i.e., perpendicular (लम्ब).",
            solutionSteps = listOf(
                "Draw circle with center O and tangent XY touching at P.",
                "OP is the shortest distance from O to line XY, so OP ⊥ XY."
            )
        ),
        PracticeQuestion(
            id = "q_math_5",
            subjectName = "Mathematics",
            chapterTitle = "Number Systems & Arithmetic",
            topicTitle = "Real Numbers",
            questionType = QuestionType.TRUE_FALSE,
            difficulty = DifficultyLevel.EASY,
            prompt = "True or False: Every irrational number is a real number.",
            hindiPrompt = "सत्य या असत्य: प्रत्येक अपरिमेय संख्या एक वास्तविक संख्या होती है।",
            options = listOf("True", "False"),
            correctAnswer = "True",
            explanation = "Real numbers consist of all rational and irrational numbers combined.",
            solutionSteps = listOf("Real Numbers (ℝ) = Rational (ℚ) ∪ Irrational (ℝ\\ℚ).")
        ),
        PracticeQuestion(
            id = "q_phy_1",
            subjectName = "Physics (Science)",
            chapterTitle = "Electricity & Light Optics",
            topicTitle = "Ohm's Law & Circuits",
            questionType = QuestionType.NUMERICAL,
            difficulty = DifficultyLevel.MEDIUM,
            prompt = "A 12 V battery is connected across a 4 Ω resistor. What current flows through the resistor (in Amperes)?",
            hindiPrompt = "12 V की बैटरी को 4 Ω प्रतिरोध से जोड़ा गया है। परिपथ में प्रवाहित धारा (ऐम्पियर में) क्या होगी?",
            options = listOf("3 A", "48 A", "0.33 A", "8 A"),
            correctAnswer = "3 A",
            explanation = "By Ohm's Law, I = V / R = 12 V / 4 Ω = 3 A.",
            solutionSteps = listOf(
                "Given V = 12 V, R = 4 Ω",
                "Ohm's Law: V = I × R => I = V / R",
                "I = 12 / 4 = 3 Amperes"
            )
        ),
        PracticeQuestion(
            id = "q_phy_2",
            subjectName = "Physics (Science)",
            chapterTitle = "Motion, Force & Newton's Laws",
            topicTitle = "Equations of Motion",
            questionType = QuestionType.ASSERTION_REASON,
            difficulty = DifficultyLevel.HARD,
            prompt = "Assertion (A): A passenger leans forward when a moving bus stops suddenly.\nReason (R): This happens due to inertia of motion.",
            hindiPrompt = "कथन (A): चलती बस के अचानक रुकने पर यात्री आगे की ओर झुक जाता है।\nकारण (R): यह गति के जड़त्व के कारण होता है।",
            options = listOf(
                "Both A and R are true, and R is the correct explanation of A",
                "Both A and R are true, but R is NOT the correct explanation of A",
                "A is true, but R is false",
                "A is false, but R is true"
            ),
            correctAnswer = "Both A and R are true, and R is the correct explanation of A",
            explanation = "The lower body stops with the bus while the upper body continues moving forward due to inertia of motion.",
            solutionSteps = listOf(
                "Newton's First Law defines inertia of motion.",
                "Upper torso resists sudden deceleration, causing forward lean."
            )
        ),
        PracticeQuestion(
            id = "q_chem_1",
            subjectName = "Chemistry (Science)",
            chapterTitle = "Chemical Reactions, Acids & Mole Concept",
            topicTitle = "pH Scale",
            questionType = QuestionType.MATCH_FOLLOWING,
            difficulty = DifficultyLevel.MEDIUM,
            prompt = "Match the pH value with its chemical nature: pH < 7, pH = 7, pH > 7.",
            hindiPrompt = "pH मान को उनकी प्रकृति से मिलाइए: pH < 7, pH = 7, pH > 7।",
            matchPairs = listOf(
                "pH < 7" to "Acidic (अम्लीय)",
                "pH = 7" to "Neutral (उदासीन)",
                "pH > 7" to "Basic / Alkaline (क्षारीय)"
            ),
            options = listOf(
                "pH<7: Acidic, pH=7: Neutral, pH>7: Basic",
                "pH<7: Basic, pH=7: Neutral, pH>7: Acidic",
                "pH<7: Neutral, pH=7: Acidic, pH>7: Basic"
            ),
            correctAnswer = "pH<7: Acidic, pH=7: Neutral, pH>7: Basic",
            explanation = "On the 0–14 pH scale, below 7 is acidic (more H⁺), 7 is neutral (pure water), and above 7 is basic.",
            solutionSteps = listOf(
                "pH 0–6.9: Acidic",
                "pH 7.0: Neutral",
                "pH 7.1–14: Basic"
            )
        ),
        PracticeQuestion(
            id = "q_bio_1",
            subjectName = "Biology & Env. Science",
            chapterTitle = "Cell Structure, Life Processes & Ecology",
            topicTitle = "Photosynthesis & Cell Organelles",
            questionType = QuestionType.MCQ,
            difficulty = DifficultyLevel.EASY,
            prompt = "Which cell organelle is known as the powerhouse of the cell because it produces ATP?",
            hindiPrompt = "किस कोशिकांग को ATP निर्माण के कारण 'कोशिका का ऊर्जाघर' कहा जाता है?",
            options = listOf("Mitochondria", "Ribosome", "Golgi Apparatus", "Lysosome"),
            correctAnswer = "Mitochondria",
            explanation = "Mitochondria perform cellular respiration to generate ATP molecules.",
            solutionSteps = listOf("Cellular respiration occurs in mitochondria -> ATP synthesis.")
        ),
        PracticeQuestion(
            id = "q_sst_1",
            subjectName = "Social Science",
            chapterTitle = "History, Civics & Constitution",
            topicTitle = "Indian Constitution",
            questionType = QuestionType.SHORT_ANSWER,
            difficulty = DifficultyLevel.MEDIUM,
            prompt = "State two key ideals enshrined in the Preamble of the Indian Constitution.",
            hindiPrompt = "भारतीय संविधान की प्रस्तावना में निहित दो प्रमुख आदर्शों का उल्लेख कीजिए।",
            correctAnswer = "Justice, Liberty, Equality, and Fraternity (Sovereign, Socialist, Secular, Democratic Republic)",
            explanation = "The Preamble secures Justice (social, economic, political), Liberty, Equality, and Fraternity for all citizens.",
            solutionSteps = listOf(
                "Ideal 1: Justice, Liberty, and Equality for all citizens.",
                "Ideal 2: Fraternity assuring the dignity of the individual and unity of the nation."
            )
        ),
        PracticeQuestion(
            id = "q_en_1",
            subjectName = "English",
            chapterTitle = "English Grammar, Translation & Composition",
            topicTitle = "Active & Passive Voice",
            questionType = QuestionType.GRAMMAR,
            difficulty = DifficultyLevel.MEDIUM,
            prompt = "Convert to Passive Voice: 'The teacher explained the theorem.'",
            hindiPrompt = "Passive Voice में बदलिए: 'The teacher explained the theorem.'",
            options = listOf(
                "The theorem was explained by the teacher.",
                "The theorem is explained by the teacher.",
                "The theorem had explained by the teacher.",
                "The theorem were explained by the teacher."
            ),
            correctAnswer = "The theorem was explained by the teacher.",
            explanation = "Simple past active (V₂) changes to 'was/were + V₃' in passive voice.",
            solutionSteps = listOf(
                "Object 'The theorem' becomes the subject.",
                "Past simple 'explained' -> 'was explained'.",
                "Add agent 'by the teacher'."
            )
        ),
        PracticeQuestion(
            id = "q_hi_1",
            subjectName = "Hindi (हिन्दी)",
            chapterTitle = "हिन्दी व्याकरण एवं लेखन कौशल",
            topicTitle = "संधि एवं समास",
            questionType = QuestionType.TRANSLATION,
            difficulty = DifficultyLevel.MEDIUM,
            prompt = "Translate into English: 'परिश्रम सफलता की कुंजी है।'",
            hindiPrompt = "अंग्रेज़ी में अनुवाद कीजिए: 'परिश्रम सफलता की कुंजी है।'",
            correctAnswer = "Hard work is the key to success.",
            explanation = "परिश्रम = Hard work, सफलता = success, कुंजी = key.",
            solutionSteps = listOf(
                "Subject: परिश्रम -> Hard work",
                "Verb: है -> is",
                "Predicate: सफलता की कुंजी -> the key to success"
            )
        ),
        PracticeQuestion(
            id = "q_sa_1",
            subjectName = "Sanskrit (संस्कृतम्)",
            chapterTitle = "संस्कृत व्याकरणम् एवं अनुवादः",
            topicTitle = "लकार परिचयः",
            questionType = QuestionType.MCQ,
            difficulty = DifficultyLevel.EASY,
            prompt = "'पठन्ति' किस लकार एवं वचन का रूप है?",
            hindiPrompt = "'पठन्ति' किस लकार एवं वचन का रूप है?",
            options = listOf(
                "लट् लकारः, प्रथम पुरुषः, बहुवचनम्",
                "लृट् लकारः, उत्तम पुरुषः, एकवचनम्",
                "लङ् लकारः, मध्यम पुरुषः, द्विवचनम्",
                "लोट् लकारः, प्रथम पुरुषः, एकवचनम्"
            ),
            correctAnswer = "लट् लकारः, प्रथम पुरुषः, बहुवचनम्",
            explanation = "पठति (एकवचन), पठतः (द्विवचन), पठन्ति (बहुवचन) लट् लकार प्रथम पुरुष के रूप हैं।",
            solutionSteps = listOf("पठ् + अन्ति = पठन्ति (लट् लकारः प्रथम पुरुष बहुवचनम्)")
        ),
        PracticeQuestion(
            id = "q_cs_1",
            subjectName = "Computer Science & IT",
            chapterTitle = "Programming, Data Structures & Networking",
            topicTitle = "Binary Logic & Python",
            questionType = QuestionType.MCQ,
            difficulty = DifficultyLevel.MEDIUM,
            prompt = "What is the binary equivalent of decimal number 25?",
            hindiPrompt = "दशमलव संख्या 25 का बाइनरी (द्विआधारी) रूप क्या है?",
            options = listOf("11001", "10101", "11010", "10011"),
            correctAnswer = "11001",
            explanation = "25 = 16 + 8 + 0 + 0 + 1 = 1×2⁴ + 1×2³ + 0×2² + 0×2¹ + 1×2⁰ = 11001.",
            solutionSteps = listOf(
                "25 ÷ 2 = 12 R 1",
                "12 ÷ 2 = 6 R 0",
                "6 ÷ 2 = 3 R 0",
                "3 ÷ 2 = 1 R 1",
                "1 ÷ 2 = 0 R 1 -> Read bottom-up: 11001"
            )
        ),
        PracticeQuestion(
            id = "q_gk_1",
            subjectName = "GK, Current Affairs & Reasoning",
            chapterTitle = "Logical Reasoning & General Awareness",
            topicTitle = "Series & Coding-Decoding",
            questionType = QuestionType.LONG_ANSWER,
            difficulty = DifficultyLevel.HARD,
            prompt = "Find the next term in the series and explain the pattern: 2, 6, 12, 20, 30, ?",
            hindiPrompt = "श्रृंखला का अगला पद ज्ञात कीजिए और नियम समझाइए: 2, 6, 12, 20, 30, ?",
            correctAnswer = "42",
            explanation = "Differences increase by 2 (+4, +6, +8, +10, +12), or n(n+1): 1×2=2, 2×3=6, ..., 6×7=42.",
            solutionSteps = listOf(
                "6 - 2 = 4",
                "12 - 6 = 6",
                "20 - 12 = 8",
                "30 - 20 = 10",
                "Next difference = 12 => 30 + 12 = 42"
            )
        )
    )

    fun questionsForSubject(subjectName: String): List<PracticeQuestion> =
        allQuestions.filter {
            it.subjectName.equals(subjectName, ignoreCase = true) ||
                it.subjectName.contains(subjectName, ignoreCase = true)
        }.ifEmpty { allQuestions }
}

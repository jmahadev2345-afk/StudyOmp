package com.example.data

import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.random.Random

enum class MathTopic(val label: String, val hindiLabel: String, val diagramType: String?) {
    ARITHMETIC("Arithmetic & Percentages", "अंकगणित एवं प्रतिशत", null),
    ALGEBRA("Algebra & Quadratics", "बीजगणित एवं द्विघात", "PARABOLA"),
    GEOMETRY("Geometry & Coordinates", "ज्यामिति एवं निर्देशांक", "TRIANGLE"),
    TRIGONOMETRY("Trigonometry", "त्रिकोणमिति", "TRIG_TRIANGLE"),
    MENSURATION("Mensuration (3D Solids)", "क्षेत्रमिति (3D ठोस)", "CYLINDER"),
    STATISTICS_PROB("Statistics & Probability", "सांख्यिकी एवं प्रायिकता", null)
}

data class MathSolverResult(
    val equationLabel: String,
    val discriminant: Double?,
    val summary: String,
    val steps: List<String>
)

object MathPracticeEngine {

    fun generateSet(
        topic: MathTopic,
        difficulty: DifficultyLevel,
        count: Int
    ): List<PracticeQuestion> {
        return (1..count).map { idx ->
            when (topic) {
                MathTopic.ARITHMETIC -> generateArithmetic(difficulty, idx)
                MathTopic.ALGEBRA -> generateAlgebra(difficulty, idx)
                MathTopic.GEOMETRY -> generateGeometry(difficulty, idx)
                MathTopic.TRIGONOMETRY -> generateTrigonometry(difficulty, idx)
                MathTopic.MENSURATION -> generateMensuration(difficulty, idx)
                MathTopic.STATISTICS_PROB -> generateStatsProb(difficulty, idx)
            }
        }
    }

    private fun generateArithmetic(difficulty: DifficultyLevel, seed: Int): PracticeQuestion {
        val base = when (difficulty) {
            DifficultyLevel.EASY -> Random.nextInt(12, 45)
            DifficultyLevel.MEDIUM -> Random.nextInt(40, 120)
            DifficultyLevel.HARD -> Random.nextInt(120, 350)
            DifficultyLevel.ADVANCED -> Random.nextInt(250, 800)
        }
        val pct = listOf(10, 15, 20, 25, 30, 40).random()
        val result = (base * pct) / 100.0
        val ansStr = if (result % 1.0 == 0.0) result.toInt().toString() else String.format("%.2f", result)
        val distractors = listOf(result + 5, abs(result - 4), result * 2).map {
            if (it % 1.0 == 0.0) it.toInt().toString() else String.format("%.2f", it)
        }.distinct().filter { it != ansStr }.take(3)
        val options = (listOf(ansStr) + distractors).shuffled()

        return PracticeQuestion(
            id = "math_arith_${System.nanoTime()}_$seed",
            subjectName = "Mathematics",
            chapterTitle = "Number Systems & Arithmetic",
            topicTitle = "Percentages & Quick Arithmetic",
            questionType = QuestionType.NUMERICAL,
            difficulty = difficulty,
            prompt = "Calculate $pct% of $base.",
            hindiPrompt = "$base का $pct% ज्ञात कीजिए।",
            options = options,
            correctAnswer = ansStr,
            explanation = "$pct% of $base = ($pct / 100) × $base = $ansStr.",
            solutionSteps = listOf(
                "Convert percentage to fraction: $pct/100",
                "Multiply by $base: ($pct × $base) / 100 = ${pct * base} / 100",
                "Answer = $ansStr"
            ),
            sourceLabel = "STUDYOMP Math Engine"
        )
    }

    private fun generateAlgebra(difficulty: DifficultyLevel, seed: Int): PracticeQuestion {
        return if (difficulty == DifficultyLevel.EASY) {
            val x = Random.nextInt(2, 15)
            val a = Random.nextInt(2, 8)
            val b = Random.nextInt(1, 20)
            val c = a * x + b
            val ans = x.toString()
            val options = listOf(ans, (x + 2).toString(), (x + 4).toString(), (abs(x - 1) + 1).toString())
                .distinct().take(4).shuffled()
            PracticeQuestion(
                id = "math_alg_${System.nanoTime()}_$seed",
                subjectName = "Mathematics",
                chapterTitle = "Algebra & Equations",
                topicTitle = "Linear Equations",
                questionType = QuestionType.FORMULA_BASED,
                difficulty = difficulty,
                prompt = "Solve for x: ${a}x + $b = $c",
                hindiPrompt = "x का मान ज्ञात कीजिए: ${a}x + $b = $c",
                options = options,
                diagramHint = "PARABOLA",
                correctAnswer = ans,
                explanation = "${a}x = $c - $b = ${c - b}, so x = ${c - b}/$a = $x.",
                solutionSteps = listOf(
                    "Subtract $b from both sides: ${a}x = ${c - b}",
                    "Divide by $a: x = ${c - b} / $a",
                    "x = $x"
                ),
                sourceLabel = "STUDYOMP Math Engine"
            )
        } else {
            val r1 = Random.nextInt(1, 9)
            val r2 = Random.nextInt(2, 10)
            val b = -(r1 + r2)
            val c = r1 * r2
            val ans = "x = $r1, $r2"
            val options = listOf(
                ans,
                "x = ${-r1}, ${-r2}",
                "x = ${r1 + 1}, $r2",
                "x = $r1, ${r2 + 2}"
            ).distinct().shuffled()
            PracticeQuestion(
                id = "math_quad_${System.nanoTime()}_$seed",
                subjectName = "Mathematics",
                chapterTitle = "Algebra & Equations",
                topicTitle = "Quadratic Equations",
                questionType = QuestionType.FORMULA_BASED,
                difficulty = difficulty,
                prompt = "Find the roots of x² ${if (b >= 0) "+ $b" else "- ${-b}"}x + $c = 0.",
                hindiPrompt = "द्विघात समीकरण x² ${if (b >= 0) "+ $b" else "- ${-b}"}x + $c = 0 के मूल ज्ञात कीजिए।",
                options = options,
                diagramHint = "PARABOLA",
                correctAnswer = ans,
                explanation = "Factoring into (x - $r1)(x - $r2) = 0 gives x = $r1 and x = $r2.",
                solutionSteps = listOf(
                    "Sum of roots = ${r1 + r2}, Product = ${r1 * r2}",
                    "Factorize: (x - $r1)(x - $r2) = 0",
                    "Therefore x = $r1 or x = $r2"
                ),
                sourceLabel = "STUDYOMP Math Engine"
            )
        }
    }

    private fun generateGeometry(difficulty: DifficultyLevel, seed: Int): PracticeQuestion {
        val triples = listOf(Triple(3, 4, 5), Triple(5, 12, 13), Triple(6, 8, 10), Triple(8, 15, 17), Triple(9, 12, 15))
        val (a, b, c) = triples.random()
        val scale = if (difficulty == DifficultyLevel.HARD || difficulty == DifficultyLevel.ADVANCED) 2 else 1
        val leg1 = a * scale
        val leg2 = b * scale
        val hyp = c * scale
        val ans = "$hyp cm"
        val options = listOf(ans, "${hyp + 2} cm", "${leg1 + leg2} cm", "${abs(hyp - 3)} cm").distinct().shuffled()
        return PracticeQuestion(
            id = "math_geo_${System.nanoTime()}_$seed",
            subjectName = "Mathematics",
            chapterTitle = "Geometry & Coordinate Plane",
            topicTitle = "Pythagoras Theorem",
            questionType = QuestionType.DIAGRAM_BASED,
            difficulty = difficulty,
            prompt = "In a right-angled triangle with base = $leg1 cm and height = $leg2 cm, find the hypotenuse.",
            hindiPrompt = "एक समकोण त्रिभुज का आधार = $leg1 सेमी तथा लम्ब = $leg2 सेमी है। कर्ण ज्ञात कीजिए।",
            diagramHint = "TRIANGLE",
            options = options,
            correctAnswer = ans,
            explanation = "By Pythagoras Theorem, H = √($leg1² + $leg2²) = √(${leg1 * leg1 + leg2 * leg2}) = $hyp cm.",
            solutionSteps = listOf(
                "H² = Base² + Height² = $leg1² + $leg2²",
                "H² = ${leg1 * leg1} + ${leg2 * leg2} = ${hyp * hyp}",
                "H = √${hyp * hyp} = $hyp cm"
            ),
            sourceLabel = "STUDYOMP Math Engine"
        )
    }

    private fun generateTrigonometry(difficulty: DifficultyLevel, seed: Int): PracticeQuestion {
        val bank = listOf(
            Triple("sin²30° + cos²30°", "1", "By fundamental identity sin²θ + cos²θ = 1 for all θ."),
            Triple("2 tan²45° + cos²30° - sin²60°", "2", "tan 45° = 1, cos 30° = √3/2, sin 60° = √3/2 => 2(1) + 3/4 - 3/4 = 2."),
            Triple("sec²60° - tan²60°", "1", "By identity 1 + tan²θ = sec²θ => sec²60° - tan²60° = 1."),
            Triple("sin 30° + cos 60°", "1", "sin 30° = 1/2 and cos 60° = 1/2 => 1/2 + 1/2 = 1.")
        )
        val (expr, ans, exp) = bank.random()
        val options = listOf("0", "1", "2", "√3").distinct().shuffled()
        return PracticeQuestion(
            id = "math_trig_${System.nanoTime()}_$seed",
            subjectName = "Mathematics",
            chapterTitle = "Trigonometry & Identities",
            topicTitle = "Standard Angles & Identities",
            questionType = QuestionType.DIAGRAM_BASED,
            difficulty = difficulty,
            prompt = "Evaluate the trigonometric expression: $expr",
            hindiPrompt = "त्रिकोणमितीय व्यंजक का मान ज्ञात कीजिए: $expr",
            diagramHint = "TRIG_TRIANGLE",
            options = options,
            correctAnswer = ans,
            explanation = exp,
            solutionSteps = listOf(
                "Substitute standard angle values (0°, 30°, 45°, 60°, 90°) or identities.",
                exp
            ),
            sourceLabel = "STUDYOMP Math Engine"
        )
    }

    private fun generateMensuration(difficulty: DifficultyLevel, seed: Int): PracticeQuestion {
        val r = listOf(7, 14).random()
        val h = listOf(5, 10, 12, 15).random()
        val csa = 2 * 22 * (r / 7) * h
        val vol = 22 * (r / 7) * r * h
        val askVolume = difficulty == DifficultyLevel.HARD || difficulty == DifficultyLevel.ADVANCED
        val ans = if (askVolume) "$vol cm³" else "$csa cm²"
        val options = if (askVolume) {
            listOf(ans, "${vol + 154} cm³", "${vol / 2} cm³", "${csa} cm³").distinct().shuffled()
        } else {
            listOf(ans, "${csa + 88} cm²", "${csa / 2} cm²", "${vol} cm²").distinct().shuffled()
        }
        return PracticeQuestion(
            id = "math_mens_${System.nanoTime()}_$seed",
            subjectName = "Mathematics",
            chapterTitle = "Mensuration (Area & Volume)",
            topicTitle = "Cylinders (π = 22/7)",
            questionType = QuestionType.DIAGRAM_BASED,
            difficulty = difficulty,
            prompt = if (askVolume) {
                "Find the Volume of a cylinder with radius r = $r cm and height h = $h cm (π = 22/7)."
            } else {
                "Find the Curved Surface Area of a cylinder with radius r = $r cm and height h = $h cm (π = 22/7)."
            },
            hindiPrompt = "त्रिज्या r = $r सेमी तथा ऊँचाई h = $h सेमी वाले बेलन का ${if (askVolume) "आयतन" else "वक्र पृष्ठीय क्षेत्रफल"} ज्ञात करें।",
            diagramHint = "CYLINDER",
            options = options,
            correctAnswer = ans,
            explanation = if (askVolume) "Volume = πr²h = (22/7)×$r×$r×$h = $vol cm³." else "CSA = 2πrh = 2×(22/7)×$r×$h = $csa cm².",
            solutionSteps = if (askVolume) {
                listOf("Volume V = πr²h", "V = (22/7) × $r × $r × $h = $vol cm³")
            } else {
                listOf("Curved Surface Area = 2πrh", "CSA = 2 × (22/7) × $r × $h = $csa cm²")
            },
            sourceLabel = "STUDYOMP Math Engine"
        )
    }

    private fun generateStatsProb(difficulty: DifficultyLevel, seed: Int): PracticeQuestion {
        val mean = Random.nextInt(12, 30)
        val mode = mean + Random.nextInt(1, 5) * 3
        val median = (mode + 2 * mean) / 3
        val ans = median.toString()
        val options = listOf(ans, (median + 2).toString(), (median - 1).toString(), (mean + 1).toString())
            .distinct().shuffled()
        return PracticeQuestion(
            id = "math_stat_${System.nanoTime()}_$seed",
            subjectName = "Mathematics",
            chapterTitle = "Statistics & Probability",
            topicTitle = "Empirical Relation",
            questionType = QuestionType.NUMERICAL,
            difficulty = difficulty,
            prompt = "If Mean = $mean and Mode = $mode, find the Median using 3 Median = Mode + 2 Mean.",
            hindiPrompt = "यदि माध्य = $mean तथा बहुलक = $mode है, तो माध्यिका ज्ञात कीजिए।",
            options = options,
            correctAnswer = ans,
            explanation = "3 Median = $mode + 2($mean) = ${mode + 2 * mean} => Median = $median.",
            solutionSteps = listOf(
                "Formula: 3 Median = Mode + 2 Mean",
                "3 Median = $mode + ${2 * mean} = ${mode + 2 * mean}",
                "Median = ${mode + 2 * mean} / 3 = $median"
            ),
            sourceLabel = "STUDYOMP Math Engine"
        )
    }

    fun solveQuadratic(a: Double, b: Double, c: Double): MathSolverResult {
        if (a == 0.0) {
            return if (b == 0.0) {
                MathSolverResult(
                    equationLabel = "Constant check: $c = 0",
                    discriminant = null,
                    summary = if (c == 0.0) "Infinite solutions (0 = 0)" else "No solution ($c ≠ 0)",
                    steps = listOf("Both x² and x coefficients are 0.")
                )
            } else {
                val root = -c / b
                MathSolverResult(
                    equationLabel = "${formatNum(b)}x + ${formatNum(c)} = 0",
                    discriminant = null,
                    summary = "Linear Root: x = ${formatNum(root)}",
                    steps = listOf(
                        "Since a = 0, this is a linear equation: ${formatNum(b)}x = ${formatNum(-c)}",
                        "x = ${formatNum(-c)} / ${formatNum(b)} = ${formatNum(root)}"
                    )
                )
            }
        }
        val d = b * b - 4 * a * c
        val eq = "${formatNum(a)}x² + (${formatNum(b)})x + (${formatNum(c)}) = 0"
        return when {
            d > 0 -> {
                val x1 = (-b + sqrt(d)) / (2 * a)
                val x2 = (-b - sqrt(d)) / (2 * a)
                MathSolverResult(
                    equationLabel = eq,
                    discriminant = d,
                    summary = "Two distinct real roots: x₁ = ${formatNum(x1)}, x₂ = ${formatNum(x2)}",
                    steps = listOf(
                        "Coefficients: a = ${formatNum(a)}, b = ${formatNum(b)}, c = ${formatNum(c)}",
                        "Discriminant D = b² - 4ac = ${formatNum(d)} > 0",
                        "x₁ = (-b + √D) / 2a = ${formatNum(x1)}",
                        "x₂ = (-b - √D) / 2a = ${formatNum(x2)}"
                    )
                )
            }
            d == 0.0 -> {
                val x = -b / (2 * a)
                MathSolverResult(
                    equationLabel = eq,
                    discriminant = d,
                    summary = "Two equal real roots: x = ${formatNum(x)}",
                    steps = listOf(
                        "Discriminant D = b² - 4ac = 0",
                        "Equal root x = -b / 2a = ${formatNum(x)}"
                    )
                )
            }
            else -> {
                val realPart = -b / (2 * a)
                val imagPart = sqrt(-d) / abs(2 * a)
                MathSolverResult(
                    equationLabel = eq,
                    discriminant = d,
                    summary = "Complex roots: ${formatNum(realPart)} ± ${formatNum(imagPart)}i",
                    steps = listOf(
                        "Discriminant D = b² - 4ac = ${formatNum(d)} < 0",
                        "No real roots exist; complex conjugate roots:",
                        "x = ${formatNum(realPart)} ± ${formatNum(imagPart)}i"
                    )
                )
            }
        }
    }

    private fun formatNum(value: Double): String {
        val clean = if (abs(value) < 1e-9) 0.0 else value
        return if (clean % 1.0 == 0.0) clean.toLong().toString() else String.format("%.3f", clean)
    }
}

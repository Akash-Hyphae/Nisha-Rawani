package com.example.data

import com.example.util.ExamHelpers

object SeedData {
    suspend fun populateIfNeeded(dao: AppDao) {
        val existingConfig = dao.getConfigOnce()
        if (existingConfig?.isSeeded == true) return

        dao.upsertConfig(
            AppConfigEntity(
                id = 1,
                teacherPin = "1234",
                coachingName = "Nisha Rawani",
                isSeeded = true,
            )
        )

        if (dao.getStudentCount() > 0) return

        // Pre-seed 4 students with unique exam passwords & parent access codes
        val aaravId = dao.insertStudent(
            StudentEntity(
                name = "Aarav Sharma",
                rollNumber = "NR101",
                batch = "Class 12 Science",
                examPassword = "NR-A7K4P2",
                parentName = "Rajesh Sharma",
                parentCode = "PAR101",
                createdAtMillis = ExamHelpers.addDaysFromToday(-30),
            )
        )
        val priyaId = dao.insertStudent(
            StudentEntity(
                name = "Priya Verma",
                rollNumber = "NR102",
                batch = "Class 12 Science",
                examPassword = "NR-P9M3W6",
                parentName = "Sunita Verma",
                parentCode = "PAR102",
                createdAtMillis = ExamHelpers.addDaysFromToday(-28),
            )
        )
        val rohanId = dao.insertStudent(
            StudentEntity(
                name = "Rohan Gupta",
                rollNumber = "NR103",
                batch = "Class 11 Science",
                examPassword = "NR-R5T8N3",
                parentName = "Manoj Gupta",
                parentCode = "PAR103",
                createdAtMillis = ExamHelpers.addDaysFromToday(-22),
            )
        )
        dao.insertStudent(
            StudentEntity(
                name = "Ananya Singh",
                rollNumber = "NR104",
                batch = "Class 12 Science",
                examPassword = "NR-S2H6Q9",
                parentName = "Meera Singh",
                parentCode = "PAR104",
                createdAtMillis = ExamHelpers.addDaysFromToday(-15),
            )
        )

        // Pre-seed 4 Tests (2 unlocked today/past, 2 date-locked for upcoming dates)
        val mathTestId = dao.insertTest(
            TestEntity(
                title = "Calculus & Vectors Drill",
                subject = "Mathematics",
                description = "Timed chapter test covering derivatives, integrals, and vector dot products.",
                durationMinutes = 10,
                unlockDateMillis = ExamHelpers.addDaysFromToday(-2),
                marksPerQuestion = 4.0,
                negativeMarks = 1.0,
                isPublished = true,
                shuffleQuestions = true,
                shuffleOptions = true,
                createdAtMillis = ExamHelpers.addDaysFromToday(-10),
            )
        )
        val physicsTestId = dao.insertTest(
            TestEntity(
                title = "Mechanics & Optics Mock",
                subject = "Physics",
                description = "Conceptual numericals from Kinematics, Rotational Motion, and Ray Optics.",
                durationMinutes = 12,
                unlockDateMillis = ExamHelpers.addDaysFromToday(0),
                marksPerQuestion = 4.0,
                negativeMarks = 1.0,
                isPublished = true,
                shuffleQuestions = true,
                shuffleOptions = true,
                createdAtMillis = ExamHelpers.addDaysFromToday(-6),
            )
        )
        val chemTestId = dao.insertTest(
            TestEntity(
                title = "Organic Chemistry Sprint",
                subject = "Chemistry",
                description = "Reaction mechanisms, IUPAC nomenclature, and equilibrium concepts.",
                durationMinutes = 15,
                unlockDateMillis = ExamHelpers.addDaysFromToday(2),
                marksPerQuestion = 4.0,
                negativeMarks = 1.0,
                isPublished = true,
                shuffleQuestions = true,
                shuffleOptions = true,
                createdAtMillis = ExamHelpers.addDaysFromToday(-3),
            )
        )
        val bioTestId = dao.insertTest(
            TestEntity(
                title = "Genetics & Cell Biology",
                subject = "Biology",
                description = "Full-syllabus practice mock on Mendelian genetics and mitosis.",
                durationMinutes = 15,
                unlockDateMillis = ExamHelpers.addDaysFromToday(6),
                marksPerQuestion = 4.0,
                negativeMarks = 1.0,
                isPublished = true,
                shuffleQuestions = true,
                shuffleOptions = true,
                createdAtMillis = ExamHelpers.addDaysFromToday(-1),
            )
        )

        val mathQuestions = listOf(
            QuestionEntity(
                testId = mathTestId,
                subject = "Mathematics",
                topic = "Derivatives",
                prompt = "What is the derivative of sin(x) with respect to x?",
                optionA = "cos(x)",
                optionB = "-cos(x)",
                optionC = "tan(x)",
                optionD = "-sin(x)",
                correctOptionIndex = 0,
                explanation = "By standard differentiation rules, d/dx[sin(x)] = cos(x).",
            ),
            QuestionEntity(
                testId = mathTestId,
                subject = "Mathematics",
                topic = "Integrals",
                prompt = "Evaluate the definite integral of 2x dx from x = 0 to x = 3.",
                optionA = "6",
                optionB = "9",
                optionC = "12",
                optionD = "3",
                correctOptionIndex = 1,
                explanation = "Antiderivative of 2x is x². Evaluating [x²] from 0 to 3 gives 9 − 0 = 9.",
            ),
            QuestionEntity(
                testId = mathTestId,
                subject = "Mathematics",
                topic = "Vectors",
                prompt = "Two vectors A and B are perpendicular if their dot product A · B equals:",
                optionA = "1",
                optionB = "-1",
                optionC = "0",
                optionD = "|A||B|",
                correctOptionIndex = 2,
                explanation = "A · B = |A||B|cos(90°) = 0 for perpendicular vectors.",
            ),
            QuestionEntity(
                testId = mathTestId,
                subject = "Mathematics",
                topic = "Derivatives",
                prompt = "If f(x) = x³ − 3x, what is f'(2)?",
                optionA = "6",
                optionB = "9",
                optionC = "3",
                optionD = "12",
                correctOptionIndex = 1,
                explanation = "f'(x) = 3x² − 3. At x = 2, f'(2) = 3(4) − 3 = 9.",
            ),
            QuestionEntity(
                testId = mathTestId,
                subject = "Mathematics",
                topic = "Limits",
                prompt = "What is the limit of (sin x) / x as x approaches 0?",
                optionA = "0",
                optionB = "∞",
                optionC = "1",
                optionD = "Does not exist",
                correctOptionIndex = 2,
                explanation = "The fundamental trigonometric limit lim(x→0) sin(x)/x = 1.",
            ),
        )

        val physicsQuestions = listOf(
            QuestionEntity(
                testId = physicsTestId,
                subject = "Physics",
                topic = "Kinematics",
                prompt = "A ball is thrown vertically upward with velocity 20 m/s. Taking g = 10 m/s², what is the maximum height reached?",
                optionA = "10 m",
                optionB = "20 m",
                optionC = "40 m",
                optionD = "5 m",
                correctOptionIndex = 1,
                explanation = "Using v² = u² − 2gh at v = 0: h = u²/(2g) = 400/20 = 20 m.",
            ),
            QuestionEntity(
                testId = physicsTestId,
                subject = "Physics",
                topic = "Rotational Motion",
                prompt = "What is the moment of inertia of a solid cylinder of mass M and radius R about its own central axis?",
                optionA = "MR²",
                optionB = "½ MR²",
                optionC = "⅖ MR²",
                optionD = "⅔ MR²",
                correctOptionIndex = 1,
                explanation = "For a uniform solid cylinder about its axis of symmetry, I = ½MR².",
            ),
            QuestionEntity(
                testId = physicsTestId,
                subject = "Physics",
                topic = "Ray Optics",
                prompt = "Which mirror always forms a virtual, erect, and diminished image of a real object?",
                optionA = "Concave mirror",
                optionB = "Plane mirror",
                optionC = "Convex mirror",
                optionD = "Parabolic mirror",
                correctOptionIndex = 2,
                explanation = "A convex mirror diverges rays, always producing a virtual, erect, diminished image.",
            ),
            QuestionEntity(
                testId = physicsTestId,
                subject = "Physics",
                topic = "Rotational Motion",
                prompt = "Torque τ is mathematically defined as the cross product of:",
                optionA = "Force and Velocity",
                optionB = "Position vector r and Force F",
                optionC = "Mass and Acceleration",
                optionD = "Momentum and Time",
                correctOptionIndex = 1,
                explanation = "Torque τ = r × F, measuring rotational effect of a force.",
            ),
            QuestionEntity(
                testId = physicsTestId,
                subject = "Physics",
                topic = "Ray Optics",
                prompt = "The SI unit of optical power of a lens is:",
                optionA = "Watt",
                optionB = "Candela",
                optionC = "Dioptre",
                optionD = "Lumen",
                correctOptionIndex = 2,
                explanation = "Optical power P = 1/f (in meters), measured in Dioptre (D).",
            ),
        )

        val chemQuestions = listOf(
            QuestionEntity(
                testId = chemTestId,
                subject = "Chemistry",
                topic = "IUPAC Naming",
                prompt = "What is the IUPAC name of CH₃-CH₂-OH?",
                optionA = "Methanol",
                optionB = "Ethanol",
                optionC = "Propanol",
                optionD = "Ethanoic acid",
                correctOptionIndex = 1,
                explanation = "A 2-carbon alcohol chain with -OH functional group is named Ethanol.",
            ),
            QuestionEntity(
                testId = chemTestId,
                subject = "Chemistry",
                topic = "Equilibrium",
                prompt = "For a pure aqueous solution at 25°C, what is the neutral pH value?",
                optionA = "0",
                optionB = "5",
                optionC = "7",
                optionD = "14",
                correctOptionIndex = 2,
                explanation = "At 25°C, [H⁺] = 10⁻⁷ M, so pH = −log(10⁻⁷) = 7.",
            ),
            QuestionEntity(
                testId = chemTestId,
                subject = "Chemistry",
                topic = "Reaction Mechanisms",
                prompt = "SN1 reactions proceed via the formation of which intermediate?",
                optionA = "Carbanion",
                optionB = "Carbocation",
                optionC = "Free radical",
                optionD = "Carbene",
                correctOptionIndex = 1,
                explanation = "SN1 is a two-step unimolecular mechanism forming a planar carbocation intermediate.",
            ),
            QuestionEntity(
                testId = chemTestId,
                subject = "Chemistry",
                topic = "IUPAC Naming",
                prompt = "Which functional group defines a ketone?",
                optionA = "-CHO",
                optionB = "-COOH",
                optionC = "-CO-",
                optionD = "-OH",
                correctOptionIndex = 2,
                explanation = "Ketones contain a carbonyl group bonded to two carbon atoms (-CO-).",
            ),
            QuestionEntity(
                testId = chemTestId,
                subject = "Chemistry",
                topic = "Equilibrium",
                prompt = "According to Le Chatelier's principle, increasing pressure favors the side with:",
                optionA = "More gas moles",
                optionB = "Fewer gas moles",
                optionC = "Higher temperature",
                optionD = "More solids",
                correctOptionIndex = 1,
                explanation = "Higher pressure shifts equilibrium to reduce total gas volume (fewer moles of gas).",
            ),
        )

        val bioQuestions = listOf(
            QuestionEntity(
                testId = bioTestId,
                subject = "Biology",
                topic = "Cell Division",
                prompt = "Which organelle is known as the powerhouse of the eukaryotic cell?",
                optionA = "Ribosome",
                optionB = "Golgi apparatus",
                optionC = "Mitochondria",
                optionD = "Lysosome",
                correctOptionIndex = 2,
                explanation = "Mitochondria synthesize ATP via cellular respiration.",
            ),
            QuestionEntity(
                testId = bioTestId,
                subject = "Biology",
                topic = "Genetics",
                prompt = "What is the classic Mendelian F2 phenotypic ratio of a monohybrid cross?",
                optionA = "1:2:1",
                optionB = "3:1",
                optionC = "9:3:3:1",
                optionD = "2:1",
                correctOptionIndex = 1,
                explanation = "A monohybrid cross yields a 3 dominant : 1 recessive phenotypic ratio.",
            ),
            QuestionEntity(
                testId = bioTestId,
                subject = "Biology",
                topic = "Cell Division",
                prompt = "During which phase of mitosis do chromosomes align at the cell equator?",
                optionA = "Prophase",
                optionB = "Metaphase",
                optionC = "Anaphase",
                optionD = "Telophase",
                correctOptionIndex = 1,
                explanation = "Chromosomes line up along the metaphase plate during Metaphase.",
            ),
            QuestionEntity(
                testId = bioTestId,
                subject = "Biology",
                topic = "Genetics",
                prompt = "DNA replication occurs during which stage of the cell cycle?",
                optionA = "G1 phase",
                optionB = "S phase",
                optionC = "G2 phase",
                optionD = "M phase",
                correctOptionIndex = 1,
                explanation = "The Synthesis (S) phase doubles the cellular DNA content.",
            ),
            QuestionEntity(
                testId = bioTestId,
                subject = "Biology",
                topic = "Molecular Biology",
                prompt = "In RNA, Adenine pairs with which nitrogenous base?",
                optionA = "Thymine",
                optionB = "Cytosine",
                optionC = "Uracil",
                optionD = "Guanine",
                correctOptionIndex = 2,
                explanation = "RNA replaces Thymine with Uracil, pairing A-U.",
            ),
        )

        val savedMathQs = mathQuestions.map { q -> q.copy(id = dao.insertQuestion(q)) }
        val savedPhysQs = physicsQuestions.map { q -> q.copy(id = dao.insertQuestion(q)) }
        dao.insertQuestions(chemQuestions)
        dao.insertQuestions(bioQuestions)

        // Seed realistic historical attempts so Teacher & Parent dashboards immediately show rich analytics
        val aaravMathAttemptId = dao.insertAttempt(
            AttemptEntity(
                testId = mathTestId,
                testTitle = "Calculus & Vectors Drill",
                subject = "Mathematics",
                studentId = aaravId,
                studentName = "Aarav Sharma",
                rollNumber = "NR101",
                score = 15.0, // 4 right (16) - 1 wrong (1)
                maxScore = 20.0,
                correctCount = 4,
                wrongCount = 1,
                unattemptedCount = 0,
                accuracyPercent = 80.0,
                timeTakenSeconds = 385,
                submittedAtMillis = ExamHelpers.addDaysFromToday(-2) + 3600_000L * 10,
                seedUsed = 10101L,
            )
        )
        dao.insertAttemptAnswers(
            savedMathQs.mapIndexed { idx, q ->
                val isCorrect = idx != 2 // missed Vectors
                AttemptAnswerEntity(
                    attemptId = aaravMathAttemptId,
                    questionId = q.id,
                    topic = q.topic,
                    subject = q.subject,
                    selectedOriginalIndex = if (isCorrect) q.correctOptionIndex else (q.correctOptionIndex + 1) % 4,
                    correctOriginalIndex = q.correctOptionIndex,
                    isCorrect = isCorrect,
                )
            }
        )

        val aaravPhysAttemptId = dao.insertAttempt(
            AttemptEntity(
                testId = physicsTestId,
                testTitle = "Mechanics & Optics Mock",
                subject = "Physics",
                studentId = aaravId,
                studentName = "Aarav Sharma",
                rollNumber = "NR101",
                score = 5.0, // 2 right (8) - 3 wrong (3)
                maxScore = 20.0,
                correctCount = 2,
                wrongCount = 3,
                unattemptedCount = 0,
                accuracyPercent = 40.0,
                timeTakenSeconds = 612,
                submittedAtMillis = ExamHelpers.addDaysFromToday(-1) + 3600_000L * 14,
                seedUsed = 10102L,
            )
        )
        dao.insertAttemptAnswers(
            savedPhysQs.mapIndexed { idx, q ->
                // Strong in Kinematics & Ray Optics Q5, weak in Rotational Motion!
                val isCorrect = idx == 0 || idx == 4
                AttemptAnswerEntity(
                    attemptId = aaravPhysAttemptId,
                    questionId = q.id,
                    topic = q.topic,
                    subject = q.subject,
                    selectedOriginalIndex = if (isCorrect) q.correctOptionIndex else (q.correctOptionIndex + 1) % 4,
                    correctOriginalIndex = q.correctOptionIndex,
                    isCorrect = isCorrect,
                )
            }
        )

        val priyaMathAttemptId = dao.insertAttempt(
            AttemptEntity(
                testId = mathTestId,
                testTitle = "Calculus & Vectors Drill",
                subject = "Mathematics",
                studentId = priyaId,
                studentName = "Priya Verma",
                rollNumber = "NR102",
                score = 20.0,
                maxScore = 20.0,
                correctCount = 5,
                wrongCount = 0,
                unattemptedCount = 0,
                accuracyPercent = 100.0,
                timeTakenSeconds = 320,
                submittedAtMillis = ExamHelpers.addDaysFromToday(-1) + 3600_000L * 11,
                seedUsed = 20201L,
            )
        )
        dao.insertAttemptAnswers(
            savedMathQs.map { q ->
                AttemptAnswerEntity(
                    attemptId = priyaMathAttemptId,
                    questionId = q.id,
                    topic = q.topic,
                    subject = q.subject,
                    selectedOriginalIndex = q.correctOptionIndex,
                    correctOriginalIndex = q.correctOptionIndex,
                    isCorrect = true,
                )
            }
        )

        val rohanPhysAttemptId = dao.insertAttempt(
            AttemptEntity(
                testId = physicsTestId,
                testTitle = "Mechanics & Optics Mock",
                subject = "Physics",
                studentId = rohanId,
                studentName = "Rohan Gupta",
                rollNumber = "NR103",
                score = 10.0, // 3 right (12) - 2 wrong (2)
                maxScore = 20.0,
                correctCount = 3,
                wrongCount = 2,
                unattemptedCount = 0,
                accuracyPercent = 60.0,
                timeTakenSeconds = 540,
                submittedAtMillis = ExamHelpers.addDaysFromToday(-1) + 3600_000L * 16,
                seedUsed = 30301L,
            )
        )
        dao.insertAttemptAnswers(
            savedPhysQs.mapIndexed { idx, q ->
                val isCorrect = idx < 3
                AttemptAnswerEntity(
                    attemptId = rohanPhysAttemptId,
                    questionId = q.id,
                    topic = q.topic,
                    subject = q.subject,
                    selectedOriginalIndex = if (isCorrect) q.correctOptionIndex else (q.correctOptionIndex + 2) % 4,
                    correctOriginalIndex = q.correctOptionIndex,
                    isCorrect = isCorrect,
                )
            }
        )
    }
}

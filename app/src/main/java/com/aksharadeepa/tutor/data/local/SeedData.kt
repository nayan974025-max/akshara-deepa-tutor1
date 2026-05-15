package com.aksharadeepa.tutor.data.local

object SeedData {
    private val chapterNames = mapOf(
        "Science" to listOf("Chemical Reactions", "Acids Bases and Salts", "Metals and Non-metals", "Life Processes", "Control and Coordination", "Reproduction", "Heredity", "Light", "Electricity", "Environment"),
        "Mathematics" to listOf("Real Numbers", "Polynomials", "Pair of Linear Equations", "Quadratic Equations", "Arithmetic Progressions", "Triangles", "Coordinate Geometry", "Trigonometry", "Circles", "Statistics"),
        "Social Studies" to listOf("Nationalism in India", "Resources and Development", "Agriculture", "Manufacturing Industries", "Lifelines of Economy", "Power Sharing", "Federalism", "Democracy and Diversity", "Money and Credit", "Globalization"),
        "Kannada" to listOf("Prose", "Poetry", "Grammar Basics", "Essay Writing", "Letter Writing", "Comprehension", "Vocabulary", "Drama", "Figures of Speech", "Revision Practice"),
        "English" to listOf("Reading Comprehension", "Grammar", "Writing Skills", "Poetry", "Prose", "Vocabulary", "Tenses", "Reported Speech", "Letter Writing", "Revision Practice"),
        "Hindi" to listOf("Grammar Basics", "Reading Comprehension", "Poetry", "Prose", "Letter Writing", "Essay Writing", "Vocabulary", "Tenses", "Figures of Speech", "Revision Practice")
    )

    fun chapters(): List<ChapterEntity> = chapterNames.entries.flatMapIndexed { subjectIndex, entry ->
        entry.value.mapIndexed { index, name ->
            ChapterEntity(
                id = subjectIndex * 10 + index + 1,
                subject = entry.key,
                name = name,
                topicCount = 4 + (index % 3)
            )
        }
    }

    fun questions(): List<QuestionEntity> = chapters().flatMap { chapter ->
        questionSet(chapter).mapIndexed { index, item ->
            QuestionEntity(
                id = chapter.id * 100 + index + 1,
                chapterId = chapter.id,
                text = item.text,
                option1 = item.options[0],
                option2 = item.options[1],
                option3 = item.options[2],
                option4 = item.options[3],
                correctOption = item.correct,
                explanation = item.explanation
            )
        }
    }

    private fun questionSet(chapter: ChapterEntity): List<QuestionSeed> {
        val specific = when (chapter.name) {
            "Life Processes" -> listOf(
                QuestionSeed("Which process helps green plants make their own food?", listOf("Respiration", "Photosynthesis", "Transpiration", "Digestion"), 2, "Photosynthesis uses sunlight, water, and carbon dioxide to prepare glucose and release oxygen."),
                QuestionSeed("Which gas is released during photosynthesis?", listOf("Carbon dioxide", "Nitrogen", "Oxygen", "Hydrogen"), 3, "Oxygen is released as a by-product when plants prepare food."),
                QuestionSeed("Which organelle contains chlorophyll?", listOf("Mitochondria", "Nucleus", "Chloroplast", "Ribosome"), 3, "Chloroplasts contain chlorophyll, the green pigment that absorbs sunlight."),
                QuestionSeed("What is the main function of stomata?", listOf("Gas exchange", "Food storage", "Seed formation", "Root growth"), 1, "Stomata are tiny pores that allow gases to move in and out of leaves."),
                QuestionSeed("Which substance is transported by xylem?", listOf("Food", "Water", "Oxygen", "Hormones"), 2, "Xylem carries water and minerals from roots to other parts of the plant.")
            )
            "Quadratic Equations" -> listOf(
                QuestionSeed("What is the standard form of a quadratic equation?", listOf("ax + b = 0", "ax2 + bx + c = 0", "a/b = c", "x + y = 0"), 2, "A quadratic equation has degree 2 and is written as ax2 + bx + c = 0, where a is not zero."),
                QuestionSeed("For ax2 + bx + c = 0, what is the discriminant?", listOf("b2 - 4ac", "a2 - 4bc", "4ac - b2", "2ab + c"), 1, "The discriminant b2 - 4ac determines the nature of roots."),
                QuestionSeed("If the discriminant is zero, the roots are:", listOf("Real and equal", "Real and unequal", "Not real", "Always negative"), 1, "A zero discriminant means both roots are real and equal."),
                QuestionSeed("How many roots can a quadratic equation have?", listOf("One only", "Two", "Three", "Four"), 2, "A quadratic equation can have two roots."),
                QuestionSeed("Which method can solve a quadratic equation?", listOf("Factorisation", "Only counting", "Map reading", "Classification"), 1, "Factorisation is one common method for solving quadratic equations.")
            )
            "Nationalism in India" -> listOf(
                QuestionSeed("Which movement was launched by Mahatma Gandhi in 1930?", listOf("Quit India Movement", "Civil Disobedience Movement", "Swadeshi Movement", "Khilafat Movement"), 2, "The Civil Disobedience Movement began with the Salt March in 1930."),
                QuestionSeed("The Salt March started from which place?", listOf("Dandi", "Sabarmati Ashram", "Champaran", "Delhi"), 2, "Gandhi started the march from Sabarmati Ashram and reached Dandi."),
                QuestionSeed("Who wrote Vande Mataram?", listOf("Tagore", "Bankim Chandra Chattopadhyay", "Sarojini Naidu", "Subhas Chandra Bose"), 2, "Bankim Chandra Chattopadhyay wrote Vande Mataram."),
                QuestionSeed("Which symbol became important during the Swadeshi movement?", listOf("Imported cloth", "Charkha", "Railway ticket", "Factory smoke"), 2, "The charkha represented self-reliance and Swadeshi production."),
                QuestionSeed("What was the aim of nationalism?", listOf("Foreign rule", "Unity and self-rule", "More taxes", "Division"), 2, "Nationalism encouraged unity and the demand for self-rule.")
            )
            "Reading Comprehension" -> listOf(
                QuestionSeed("What is the first step in reading comprehension?", listOf("Ignore the title", "Read the passage carefully", "Choose answers randomly", "Skip keywords"), 2, "Understanding the passage comes before answering questions."),
                QuestionSeed("A main idea is:", listOf("A spelling mistake", "The central point", "A page number", "A punctuation mark"), 2, "The main idea is the central message of a passage."),
                QuestionSeed("Context clues help you find:", listOf("Word meaning", "Ink color", "Book price", "Page size"), 1, "Nearby words can help explain an unfamiliar word."),
                QuestionSeed("A summary should be:", listOf("Longer than the passage", "Short and accurate", "Unrelated", "Only examples"), 2, "A summary gives the key points briefly and correctly."),
                QuestionSeed("Inference means:", listOf("Copying exactly", "Understanding an unstated idea", "Counting lines", "Changing the topic"), 2, "An inference uses clues from the text and your understanding.")
            )
            else -> defaultQuestions(chapter)
        }
        return specific.take(5).let { if (it.size == 5) it else it + defaultQuestions(chapter).drop(it.size) }
    }

    private fun defaultQuestions(chapter: ChapterEntity): List<QuestionSeed> = listOf(
        QuestionSeed("In ${chapter.name}, what should you learn first?", listOf("Core definition", "Unrelated facts", "Random examples", "Page decoration"), 1, "Every chapter becomes easier after the core definition or central idea is clear."),
        QuestionSeed("Which habit improves mastery in ${chapter.name}?", listOf("Skipping revision", "Practicing questions", "Avoiding notes", "Guessing answers"), 2, "Practice questions reveal gaps and strengthen recall."),
        QuestionSeed("What is the best way to revise ${chapter.name}?", listOf("Read once only", "Use notes and examples", "Ignore mistakes", "Study without checking answers"), 2, "Notes, examples, and correction of mistakes make revision effective."),
        QuestionSeed("If your score is low in ${chapter.name}, what should you do?", listOf("Review weak points", "Stop studying", "Delete progress", "Skip the subject"), 1, "Weak points should be reviewed with targeted practice."),
        QuestionSeed("A completed topic should be marked only after:", listOf("Understanding and practice", "Opening the page", "Changing settings", "Leaving the app"), 1, "Completion should mean the student has understood and practiced the topic.")
    )

    private data class QuestionSeed(
        val text: String,
        val options: List<String>,
        val correct: Int,
        val explanation: String
    )
}

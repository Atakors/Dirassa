package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EducationRepository(private val appDao: AppDao) {

    val allCourses: Flow<List<Course>> = appDao.getAllCourses()
    val userProfile: Flow<UserProfile?> = appDao.getUserProfile()
    val allProgress: Flow<List<UserProgress>> = appDao.getAllUserProgress()
    val educatorFeedback: Flow<List<EducatorFeedback>> = appDao.getEducatorFeedback()

    fun getCoursesByGrade(grade: String): Flow<List<Course>> = appDao.getCoursesByGrade(grade)
    fun getLessonsForCourse(courseId: String): Flow<List<Lesson>> = appDao.getLessonsForCourse(courseId)
    fun getQuizQuestionsForLesson(lessonId: String): Flow<List<QuizQuestion>> = appDao.getQuizQuestionsForLesson(lessonId)

    suspend fun saveLessonCompletion(lessonId: String, completed: Boolean, currentXp: Int): UserProgress {
        val existingProgress = appDao.getAllUserProgress().firstOrNull()?.find { it.lessonId == lessonId }
        val finalQuizCompleted = existingProgress?.quizCompleted ?: false
        val finalQuizScore = existingProgress?.maxQuizScore ?: 0
        
        val progress = UserProgress(
            lessonId = lessonId,
            completed = completed,
            quizCompleted = finalQuizCompleted,
            maxQuizScore = finalQuizScore
        )
        appDao.insertProgress(progress)

        // Award XP if completing for the first time
        if (completed && !(existingProgress?.completed ?: false)) {
            awardXp(15) // +15 XP for reading lesson
        }
        return progress
    }

    suspend fun saveQuizResult(lessonId: String, scorePercentage: Int): UserProgress {
        val existingProgress = appDao.getAllUserProgress().firstOrNull()?.find { it.lessonId == lessonId }
        val completed = existingProgress?.completed ?: false
        val previousPercentage = existingProgress?.maxQuizScore ?: 0
        
        val progress = UserProgress(
            lessonId = lessonId,
            completed = completed,
            quizCompleted = true,
            maxQuizScore = maxOf(previousPercentage, scorePercentage)
        )
        appDao.insertProgress(progress)

        // Award XP on quiz completion based on score
        if (scorePercentage >= 50 && previousPercentage < 50) {
            val xpBonus = if (scorePercentage == 100) 50 else 30
            awardXp(xpBonus)
        }
        return progress
    }

    suspend fun awardXp(amount: Int) {
        val currentProfile = appDao.getUserProfile().firstOrNull()
        if (currentProfile != null) {
            val newXp = currentProfile.xp + amount
            val newLevel = (newXp / 100) + 1 // 100 XP per level
            
            // Re-evaluate badges
            val currentBadges = currentProfile.badgesString.split(",").filter { it.isNotBlank() }.toMutableSet()
            if (newLevel >= 2) currentBadges.add("LEVEL_TWO")
            if (newLevel >= 5) currentBadges.add("LEVEL_FIVE")
            if (currentProfile.streak >= 3) currentBadges.add("STREAK_STRIKER")

            val updatedProfile = currentProfile.copy(
                xp = newXp,
                level = newLevel,
                badgesString = currentBadges.joinToString(",")
            )
            appDao.insertUserProfile(updatedProfile)
        }
    }

    suspend fun updateStudentNameAndGrade(name: String, grade: String) {
        val currentProfile = appDao.getUserProfile().firstOrNull()
        if (currentProfile != null) {
            appDao.insertUserProfile(
                currentProfile.copy(name = name, grade = grade)
            )
        } else {
            appDao.insertUserProfile(
                UserProfile(
                    name = name,
                    grade = grade,
                    xp = 0,
                    streak = 1,
                    level = 1,
                    badgesString = "WELCOME_BADGE"
                )
            )
        }
    }

    suspend fun addEducatorFeedback(subject: String, feedbackAr: String, feedbackFr: String, author: String = "Prof. Benali") {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val currentDate = sdf.format(Date())
        appDao.insertFeedback(
            EducatorFeedback(
                textAr = feedbackAr,
                textFr = feedbackFr,
                date = currentDate,
                author = author,
                targetSubject = subject
            )
        )
    }

    suspend fun deleteFeedback(id: Int) {
        appDao.deleteFeedbackById(id)
    }

    suspend fun checkAndSeedDatabase() {
        // Inspect current database courses
        val existingCourses = appDao.getAllCourses().firstOrNull() ?: emptyList()
        val existingLessons = appDao.getAllLessons().firstOrNull() ?: emptyList()
        val hasLegacies = existingCourses.any { it.grade == "BAC" || it.grade == "BEM" }
        
        // Force re-seeding if the user has legacy databases, or simply has the old sparse curriculum structure (< 12 lessons)
        val needsReSeeding = hasLegacies || existingLessons.size < 12
        
        if (needsReSeeding) {
            appDao.clearCourses()
            appDao.clearLessons()
            appDao.clearQuizQuestions()
            appDao.clearProgress()
        } else if (existingCourses.isNotEmpty()) {
            return // Already seeded with the high-fidelity curriculum!
        }

        // Seed Courses for 3 Years of Primary School English (3AP, 4AP, 5AP)
        val courses = listOf(
            // 3AP Courses (3rd Year Primary English)
            Course(
                id = "3ap_basics",
                titleAr = "Me, My Family and My Friends (3AP)",
                titleFr = "Moi, Ma Famille et Mes Amis (3AP)",
                grade = "3AP",
                iconName = "face",
                colorHex = "#2E7D32" 
            ),
            Course(
                id = "3ap_school",
                titleAr = "My School and Colors (3AP)",
                titleFr = "Mon École et les Couleurs (3AP)",
                grade = "3AP",
                iconName = "palette",
                colorHex = "#1565C0" 
            ),
            
            // 4AP Courses (4th Year Primary English)
            Course(
                id = "4ap_family_friends",
                titleAr = "Family and Friends (4AP)",
                titleFr = "Famille et Amis (4AP)",
                grade = "4AP",
                iconName = "groups",
                colorHex = "#E65100" 
            ),
            Course(
                id = "4ap_food_sports",
                titleAr = "Food, Sports and Leisure (4AP)",
                titleFr = "Nourriture, Sports et Loisirs (4AP)",
                grade = "4AP",
                iconName = "sports_soccer",
                colorHex = "#D84315" 
            ),

            // 5AP Courses (5th Year Primary English)
            Course(
                id = "5ap_jobs_travel",
                titleAr = "Jobs, Travel and Transport (5AP)",
                titleFr = "Métiers, Voyages et Transports (5AP)",
                grade = "5AP",
                iconName = "flight_takeoff",
                colorHex = "#00838F" 
            ),
            Course(
                id = "5ap_animals_shopping",
                titleAr = "Animals, Health and Shopping (5AP)",
                titleFr = "Animaux, Santé et Shopping (5AP)",
                grade = "5AP",
                iconName = "storefront",
                colorHex = "#6A1B9A" 
            )
        )
        appDao.insertCourses(courses)

        // Seed Lessons
        val lessons = listOf(
            // ================= 3AP BASICS COURSES =================
            Lesson(
                id = "3ap_basics_l1",
                courseId = "3ap_basics",
                titleAr = "التحيات والتعريف بنفسي (Greetings & Introducing Myself)",
                titleFr = "Salutations et Présentation",
                contentAr = "مرحباً بك في عالم اللغة الإنجليزية الرائع! لنتعلم كيف نحيي بعضنا بعضاً بالإنجليزية:\n\n" +
                        "1. التحيات الأساسية (Greetings):\n" +
                        "- Hello! / Hi! (هَلو / هاي) = مرحباً! 👋\n" +
                        "- Goodbye! (غود باي) = وداعاً! 👋\n" +
                        "- Good morning! (غود مورنينغ) = صباح الخير! ☀️\n\n" +
                        "2. السؤال عن الاسم والتعريف بالنفس:\n" +
                        "- What is your name? (وات إز يور نايم؟) = ما هو اسمك؟ 🤔\n" +
                        "- My name is Yacine. (ماي نايم إز ياسين) = اسمي ياسين. 👦\n" +
                        "- Nice to meet you! (نايس تو ميت يو) = سررت بلقائك! 😊\n\n" +
                        "3. كيف حالك؟ (How are you?):\n" +
                        "- How are you? (هاو آر يو؟) = كيف حالك؟ ❤️\n" +
                        "- I am fine, thank you! (آي آم فاين، ثانك يو) = أنا بخير، شكراً لك! 👍",
                contentFr = "Bienvenue dans le monde magique de l'anglais ! Apprenons à nous saluer et nous présenter :\n\n" +
                        "1. Les Salutations (Greetings) :\n" +
                        "- Hello! / Hi! = Bonjour ! / Salut ! 👋\n" +
                        "- Goodbye! = Au revoir ! 👋\n" +
                        "- Good morning! = Bon matin ! / Bonjour (le matin) ! ☀️\n\n" +
                        "2. Se Présenter :\n" +
                        "- What is your name? = Comment t'appelles-tu ? 🤔\n" +
                        "- My name is Yacine. = Je m'appelle Yacine. 👦\n" +
                        "- Nice to meet you! = Ravi de te rencontrer ! 😊\n\n" +
                        "3. Prendre des nouvelles (How are you?) :\n" +
                        "- How are you? = Comment vas-tu ? ❤️\n" +
                        "- I am fine, thank you! = Je vais bien, merci ! 👍",
                order = 1
            ),
            Lesson(
                id = "3ap_basics_l2",
                courseId = "3ap_basics",
                titleAr = "أفراد عائلتي اللطيفة وأصدقائي (My Family & Friends)",
                titleFr = "Ma Famille et Mes Amis",
                contentAr = "العائلة والأصدقاء هم كنزنا الغالي! لنتعلم كيف ننادي أفراد عائلتنا بالإنجليزية:\n\n" +
                        "1. عائلتي الحبيبة (My Family):\n" +
                        "- Father (فاذر) / Dad (داد) = الأب 👨\n" +
                        "- Mother (ماذر) / Mum (مام) = الأم 👩\n" +
                        "- Brother (براذر) = الأخ 👦\n" +
                        "- Sister (سيستر) = الأخت 👧\n" +
                        "- Grandfather (غراند فاذر) = الجد 👴\n" +
                        "- Grandmother (غراند ماذر) = الجدة 👵\n\n" +
                        "2. السؤال والإجابة عن أفراد العائلة:\n" +
                        "- Who is this? (هو إز ذيس؟) = من هذا؟\n" +
                        "- This is my father. (ذيس إز ماي فاذر) = هذا أبي. 👉👨\n" +
                        "- This is my friend. (ذيس إز ماي فريند) = هذا صديقي. 👉👦\n\n" +
                        "3. عبارة بيداغوجية جميلة:\n" +
                        "- I love my family and my friends! (أنا أحب عائلتي وأصدقائي!) ❤️✨",
                contentFr = "La famille et les amis sont précieux ! Découvrons leurs noms en anglais :\n\n" +
                        "1. Ma Famille (My Family) :\n" +
                        "- Father / Dad = Le père / Papa 👨\n" +
                        "- Mother / Mum = La mère / Maman 👩\n" +
                        "- Brother = Le frère 👦\n" +
                        "- Sister = La sœur 👧\n" +
                        "- Grandfather = Le grand-père 👴\n" +
                        "- Grandmother = La grand-mère 👵\n\n" +
                        "2. Poser des questions sur quelqu'un :\n" +
                        "- Who is this? = Qui est-ce ?\n" +
                        "- This is my father. = C'est mon père. 👉👨\n" +
                        "- This is my friend. = C'est mon ami(e). 👉👦\n\n" +
                        "3. Expression clé :\n" +
                        "- I love my family and my friends! = J'aime ma famille et mes amis ! ❤️✨",
                order = 2
            ),
            Lesson(
                id = "3ap_basics_l3",
                courseId = "3ap_basics",
                titleAr = "أجزاء الجسم والأفعال البسيطة (Body Parts & Actions)",
                titleFr = "Le Corps Humain et Actions",
                contentAr = "لنتعلم أسماء أجزاء الجسم والوظائف الأساسية:\n\n" +
                        "1. أجزاء جسمي الجميلة (Body Parts):\n" +
                        "- Head (هيد) = رأس 🧠\n" +
                        "- Hand (هاند) = يد ✋\n" +
                        "- Foot (فوت) = قدم 🦶 (جمعه Feet أقدام)\n" +
                        "- Eye (آي) = عين 👁️\n" +
                        "- Ear (إير) = أذن 👂\n" +
                        "- Mouth (ماوث) = فم 👄\n" +
                        "- Nose (نوز) = أنف 👃\n\n" +
                        "2. أفعال الحركة والتعليمات الصفية (Classroom Actions):\n" +
                        "- Stand up! (ستاند أب) = قِف! 🧍\n" +
                        "- Sit down! (سيت داون) = اجلس! 🧎\n" +
                        "- Show me! (شو مي) = أرِني! 👉\n" +
                        "- Point to! (بوينت تو) = أشِر إلى! ☝️\n" +
                        "- Look! (لوك) = انظر! 👀\n" +
                        "- Listen! (ليسن) = استمع! 👂",
                contentFr = "Apprenons à nommer les parties de notre corps et les actions simples de base :\n\n" +
                        "1. Mon Corps (Body Parts) :\n" +
                        "- Head = Tête 🧠\n" +
                        "- Hand = Main ✋\n" +
                        "- Foot = Pied 🦶 (au pluriel: Feet)\n" +
                        "- Eye = Œil 👁️\n" +
                        "- Ear = Oreille 👂\n" +
                        "- Mouth = Bouche 👄\n" +
                        "- Nose = Nez 👃\n\n" +
                        "2. Actions claires en classe (Classroom Actions) :\n" +
                        "- Stand up! = Lève-toi ! 🧍\n" +
                        "- Sit down! = Assieds-toi ! 🧎\n" +
                        "- Show me! = Montre-moi ! 👉\n" +
                        "- Point to! = Pointe de l'index vers ! ☝️\n" +
                        "- Look! = Regarde ! 👀\n" +
                        "- Listen! = Écoute ! 👂",
                order = 3
            ),

            // ================= 3AP SCHOOL COURSES =================
            Lesson(
                id = "3ap_school_l1",
                courseId = "3ap_school",
                titleAr = "أدواتي المدرسية الرائعة (My School Objects)",
                titleFr = "Mes Fournitures Scolaires",
                contentAr = "محفظتي المليئة بالأدوات تساعدني على الدراسة بنشاط! لنتعرف على أسمائها بالإنجليزية:\n\n" +
                        "1. في محفظتي (In My Schoolbag):\n" +
                        "- Schoolbag (سكول باق) = محفظة / حقيبة مدرسية 🎒\n" +
                        "- Pen (بين) = قلم جاف 🖊️\n" +
                        "- Pencil (بينسل) = قلم رصاص ✏️\n" +
                        "- Ruler (رولر) = مسطرة 📏\n" +
                        "- Book (بوك) = كتاب 📖\n" +
                        "- Copybook (كوبي بوك) = كراس 📓\n" +
                        "- Eraser (إيريسر) = ممحاة 🧽\n" +
                        "- Pencil case (بينسل كيس) = مقلمة 👝\n" +
                        "- Desk (ديسك) = مكتب / طاولة الدراسة ✏️\n" +
                        "- Board (بورد) = سبورة 📋",
                contentFr = "Qu'y a-t-il dans notre cartable d'écolier ? Apprenons les objets de classe en anglais :\n\n" +
                        "1. Mes affaires d'école (School Objects) :\n" +
                        "- Schoolbag = Cartable / Sac à dos 🎒\n" +
                        "- Pen = Stylo 🖊️\n" +
                        "- Pencil = Crayon ✏️\n" +
                        "- Ruler = Règle 📏\n" +
                        "- Book = Livre 📖\n" +
                        "- Copybook = Cahier 📓\n" +
                        "- Eraser = Gomme 🧽\n" +
                        "- Pencil case = Trousse 👝\n" +
                        "- Desk = Bureau / Table de classe ✏️\n" +
                        "- Board = Tableau 📋",
                order = 1
            ),
            Lesson(
                id = "3ap_school_l2",
                courseId = "3ap_school",
                titleAr = "الألوان الجذابة والأرقام 1-10 (Colors & Numbers 1-10)",
                titleFr = "Couleurs et Nombres 1 à 10",
                contentAr = "ما أجمل الألوان والأعداد! لنتعلمها بالإنجليزية بطريقة سهلة:\n\n" +
                        "1. ألواني المفضلة (Colors):\n" +
                        "- Red (ريد) = أحمر 🔴\n" +
                        "- Blue (بلو) = أزرق 🔵\n" +
                        "- Green (غرين) = أخضر 🟢\n" +
                        "- Yellow (ييلو) = أصفر 🟡\n" +
                        "- Black (بلاك) = أسود ⚫\n" +
                        "- White (وايت) = أبيض ⚪\n" +
                        "- Orange (أورنج) = برتقالي 🟠\n" +
                        "- Pink (بينك) = وردي 🌸\n\n" +
                        "2. أرقامي الجميلة (Numbers 1 to 10):\n" +
                        "- One (1) - Two (2) - Three (3) - Four (4) - Five (5)\n" +
                        "- Six (6) - Seven (7) - Eight (8) - Nine (9) - Ten (10)\n\n" +
                        "3. كيف نسأل عن اللون والعدد:\n" +
                        "- What color is this? = ما هو هذا اللون؟ 🤔 -> It is red. = إنه أحمر.\n" +
                        "- How many books? = كم عد الكتب؟ 📚 -> Three books. = ثلاثة كتب.",
                contentFr = "Rendons notre anglais coloré et chiffré ! Découvrons les couleurs et les nombres :\n\n" +
                        "1. Mes Couleurs (Colors) :\n" +
                        "- Red = Rouge 🔴\n" +
                        "- Blue = Bleu 🔵\n" +
                        "- Green = Vert 🟢\n" +
                        "- Yellow = Jaune 🟡\n" +
                        "- Black = Noir ⚫\n" +
                        "- White = Blanc ⚪\n" +
                        "- Orange = Orange 🟠\n" +
                        "- Pink = Rose 🌸\n\n" +
                        "2. Compter jusqu'à 10 (Numbers) :\n" +
                        "- One (1) - Two (2) - Three (3) - Four (4) - Five (5)\n" +
                        "- Six (6) - Seven (7) - Eight (8) - Nine (9) - Ten (10)\n\n" +
                        "3. Poser des questions simples :\n" +
                        "- What color is this? = De quelle couleur est-ce ? 🤔 -> It is red. = C'est rouge.\n" +
                        "- How many books? = Combien de livres y a-t-il ? 📚 -> Three books. = Trois livres.",
                order = 2
            ),

            // ================= 4AP FAMILY & FRIENDS COURSES =================
            Lesson(
                id = "4ap_family_friends_l1",
                courseId = "4ap_family_friends",
                titleAr = "وصف الأشخاص والصفات (Describing People & Adjectives)",
                titleFr = "Décrire les Personnes",
                contentAr = "سنتعلم في السنة الرابعة كيف نصف الأصدقاء والأقارب بصفات دقيقة ولطيفة:\n\n" +
                        "1. أهم الصفات (Adjectives):\n" +
                        "- Tall (تول) = طويل 📏 / Short (شورت) = قصير\n" +
                        "- Big (بيق) = كبير 🐘 / Small (سمول) = صغير 🐭\n" +
                        "- Fat (فات) = سمين / Thin (ثين) = نحيف\n" +
                        "- Young (يانغ) = شاب / صغير السن 👦 / Old (أولد) = كبير في السن / عجوز 👴\n" +
                        "- Beautiful (بيوتيفل) = جميلة 🌸 / Handsome (هاندسم) = وسيم 👦\n\n" +
                        "2. أمثلة في الوصف:\n" +
                        "- My father is tall. (أبي طويل القامة) 👨\n" +
                        "- My grandfather is old. (جدي كبير في السن) 👴\n" +
                        "- She has big brown eyes. (هي تملك عينين بنيتين كبيرتين) 👁️👁️",
                contentFr = "En 4ème année, apprenons à décrire physiquement nos proches et amis :\n\n" +
                        "1. Adjectifs importants (Adjectives) :\n" +
                        "- Tall = Grand de taille 📏 / Short = Petit de taille\n" +
                        "- Big = Grand/Gros 🐘 / Small = Petit 🐭\n" +
                        "- Fat = Fort/Gros / Thin = Mince/Maigre\n" +
                        "- Young = Jeune 👦 / Old = Vieux / Âgé 👴\n" +
                        "- Beautiful = Belle (fille) 🌸 / Handsome = Beau (garçon) 👦\n\n" +
                        "2. Exemples concrets :\n" +
                        "- My father is tall. = Mon père est grand. 👨\n" +
                        "- My grandfather is old. = Mon grand-père est âgé. 👴\n" +
                        "- She has big brown eyes. = Elle a de grands yeux marrons. 👁️👁️",
                order = 1
            ),
            Lesson(
                id = "4ap_family_friends_l2",
                courseId = "4ap_family_friends",
                titleAr = "ملابسي الجميلة والمظهر (My Clothes & Outfits)",
                titleFr = "Mes Vêtements & Tenues",
                contentAr = "لنتعلم كيف نعبر عما نرتديه من ملابس باللغة الإنجليزية:\n\n" +
                        "1. أسماء الملابس الشائعة (Clothes):\n" +
                        "- Dress (دريس) = فستان 👗\n" +
                        "- Shirt (شيرت) = قميص 👔\n" +
                        "- T-shirt (تي شيرت) = قميص بنصف كم 👕\n" +
                        "- Trousers (تراوزرز) = سروال 👖\n" +
                        "- Skirt (سكيرت) = تنورة 👗\n" +
                        "- Shoes (شوز) = حذاء 👟\n" +
                        "- Socks (سوكس) = جوارب 🧦\n" +
                        "- Cap (كاب) = قبعة 🧢\n" +
                        "- Jacket (جاكيت) = معطف / سترة 🧥\n\n" +
                        "2. كيف تعبر عما ترتديه:\n" +
                        "- What are you wearing? (وات آر يو ويرنغ؟) = ماذا ترتدي؟ 🤔\n" +
                        "- I am wearing a blue shirt and black shoes. (أنا أرتدي قميصاً أزرق وحذاءً أسود).",
                contentFr = "Apprenons à parler de notre garde-robe et de ce qu'on porte en anglais :\n\n" +
                        "1. Les Vêtements (Clothes) :\n" +
                        "- Dress = Robe 👗\n" +
                        "- Shirt = Chemise 👔\n" +
                        "- T-shirt = T-shirt 👕\n" +
                        "- Trousers = Pantalon 👖\n" +
                        "- Skirt = Jupe 👗\n" +
                        "- Shoes = Chaussures 👟\n" +
                        "- Socks = Chaussettes 🧦\n" +
                        "- Cap = Casquette 🧢\n" +
                        "- Jacket = Veste / Blouson 🧥\n\n" +
                        "2. Formuler une phrase :\n" +
                        "- What are you wearing? = Que portes-tu ? 🤔\n" +
                        "- I am wearing a blue shirt and black shoes. = Je porte une chemise bleue et des chaussures noires.",
                order = 2
            ),
            Lesson(
                id = "4ap_family_friends_l3",
                courseId = "4ap_family_friends",
                titleAr = "بيتي الجميل وغرف المنزل (My Sweet Home & Rooms)",
                titleFr = "Ma Jolie Maison & les Pièces",
                contentAr = "المنزل هو ملجأ العائلة الدافئ. لنتعلم غرفه ومحتوياته بالإنجليزية:\n\n" +
                        "1. غرف المنزل (Rooms of the house):\n" +
                        "- Bedroom (بيدروم) = غرفة النوم 🛏️\n" +
                        "- Living room (ليفينغ روم) = غرفة المعيشة / الجلوس 🛋️\n" +
                        "- Kitchen (كيتشن) = المطبخ 🍳\n" +
                        "- Bathroom (باثروم) = الحمام 🛀\n" +
                        "- Dining room (داينينغ روم) = غرفة الطعام 🍽️\n" +
                        "- Garden (غاردن) = الحديقة 🏡\n" +
                        "- Garage (غاراج) = مرآب السيارة 🚗\n\n" +
                        "2. السؤال عن مكان التواجد:\n" +
                        "- Where is dad? (وير إز داد؟) = أين أبي؟ 🤔\n" +
                        "- He is in the kitchen. (هو في المطبخ) 🍳\n" +
                        "- I sleep in my bedroom. (أنا أنام في غرفة نومي) 🛏️",
                contentFr = "Apprenons à décrire les différentes pièces de notre maison :\n\n" +
                        "1. Les Pièces de la Maison (Rooms) :\n" +
                        "- Bedroom = Chambre à coucher 🛏️\n" +
                        "- Living room = Salon / Salle de séjour 🛋️\n" +
                        "- Kitchen = Cuisine 🍳\n" +
                        "- Bathroom = Salle de bain 🛀\n" +
                        "- Dining room = Salle à manger 🍽️\n" +
                        "- Garden = Jardin 🏡\n" +
                        "- Garage = Garage 🚗\n\n" +
                        "2. Se repérer dans la maison :\n" +
                        "- Where is dad? = Où est papa ? 🤔\n" +
                        "- He is in the kitchen. = Il est dans la cuisine. 🍳\n" +
                        "- I sleep in my bedroom. = Je dors dans ma chambre. 🛏️",
                order = 3
            ),

            // ================= 4AP FOOD & SPORTS COURSES =================
            Lesson(
                id = "4ap_food_sports_l1",
                courseId = "4ap_food_sports",
                titleAr = "الأكل الصحي اللذيذ والفواكه (Yummy Food & Fruits)",
                titleFr = "Nourriture Saine et Fruits",
                contentAr = "التغذية الصحية تمنحنا قوة الذكاء والنشاط البدني! لنتعلم أسماء الأطعمة اللذيذة:\n\n" +
                        "1. الفواكه الطازجة (Fruits):\n" +
                        "- Apple (أبل) = تفاحة 🍎\n" +
                        "- Banana (بانانا) = موزة 🍌\n" +
                        "- Dates (دايتس) = تمر (مشرق بالصحة في الجزائر) 🌴\n" +
                        "- Orange (أورنج) = برتقالة 🍊\n" +
                        "- Grapes (غرايبس) = عنب 🍇\n\n" +
                        "2. وجبات الغذاء الصحي والشراب (Healthy Food & Drinks):\n" +
                        "- Milk (ميلك) = حليب 🥛\n" +
                        "- Water (واتر) = ماء وعنصر الحياة 💧\n" +
                        "- Bread (بريد) = خبز 🍞\n" +
                        "- Cheese (شيز) = جبن 🧀\n" +
                        "- Honey (هاني) = عسل طبيعي 🍯\n" +
                        "- Soup (سوب) = حريرة / شوربة 🥣\n\n" +
                        "3. جملة مفيدة:\n" +
                        "- I eat healthy food every day! (أنا آكل طعاماً صحياً كل يوم).",
                contentFr = "Manger sainement fortifie notre esprit et notre corps ! Apprenons de délicieux mots :\n\n" +
                        "1. Les Fruits (Fruits) :\n" +
                        "- Apple = Pomme 🍎\n" +
                        "- Banana = Banane 🍌\n" +
                        "- Dates = Dattes (très célèbres en Algérie) 🌴\n" +
                        "- Orange = Orange 🍊\n" +
                        "- Grapes = Raisin 🍇\n\n" +
                        "2. Aliments et Boissons Sains (Healthy Food & Drinks) :\n" +
                        "- Milk = Lait 🥛\n" +
                        "- Water = Eau 💧\n" +
                        "- Bread = Pain 🍞\n" +
                        "- Cheese = Fromage 🧀\n" +
                        "- Honey = Miel 🍯\n" +
                        "- Soup = Soupe / Chorba 🥣\n\n" +
                        "3. Phrase clé :\n" +
                        "- I eat healthy food every day! = Je mange sainement tous les jours !",
                order = 1
            ),
            Lesson(
                id = "4ap_food_sports_l2",
                courseId = "4ap_food_sports",
                titleAr = "الرياضة وهوايات الأطفال الرائعة (Sports, Toys & Hobbies)",
                titleFr = "Sports, Jouets et Loisirs",
                contentAr = "الرياضة تنشط العقل والجسم، واللعب يمنحنا السعادة! لنتعرف على أسمائهم بالإنجليزية:\n\n" +
                        "1. رياضتي المفضلة (My Favorite Sport):\n" +
                        "- Football (فوتبول) = كرة القدم ⚽\n" +
                        "- Basketball (باصكتبول) = كرة السلة 🏀\n" +
                        "- Running (رانينغ) = الجري / العدو 🏃\n" +
                        "- Swimming (سويمينغ) = السباحة 🏊\n" +
                        "- Tennis (تنس) = كرة المضرب 🎾\n\n" +
                        "2. ألعابي وهواياتي الجميلة (Toys & Hobbies):\n" +
                        "- Ball (بول) = كرة 🎈\n" +
                        "- Doll (دول) = دمية 🧸\n" +
                        "- Kite (كايت) = طائرة ورقية 🪁\n" +
                        "- Train (ترين) = قطار لعبة 🚊\n" +
                        "- Bicycle / Bike (بايسكل) = دراجة هوائية 🚲\n" +
                        "- Robot (روبرت) = رجل آلي 🤖\n\n" +
                        "3. التعبير عن التفضيل:\n" +
                        "- What is your favorite sport? (ما هي رياضتك المفضلة؟) 🤔\n" +
                        "- My favorite sport is football. (رياضتي المفضلة هي كرة القدم) ⚽🇩🇿",
                contentFr = "Le sport fortifie le corps et jouer nous rend heureux ! Apprenons de superbes mots :\n\n" +
                        "1. Les Sports (Sports) :\n" +
                        "- Football = Football ⚽\n" +
                        "- Basketball = Basketball 🏀\n" +
                        "- Running = Course à pied 🏃\n" +
                        "- Swimming = Natation 🏊\n" +
                        "- Tennis = Tennis 🎾\n\n" +
                        "2. Mes Jouets et Hobbies (Toys & Hobbies) :\n" +
                        "- Ball = Ballon / Balle 🎈\n" +
                        "- Doll = Poupée 🧸\n" +
                        "- Kite = Cerf-volant 🪁\n" +
                        "- Train = Petit train en jouet 🚊\n" +
                        "- Bicycle / Bike = Vélo 🚲\n" +
                        "- Robot = Robot 🤖\n\n" +
                        "3. Parler de ses goûts :\n" +
                        "- What is your favorite sport? = Quel est ton sport favori ? 🤔\n" +
                        "- My favorite sport is football. = Mon sport préféré est le football. ⚽🇩🇿",
                order = 2
            ),

            // ================= 5AP JOBS & TRAVEL COURSES =================
            Lesson(
                id = "5ap_jobs_travel_l1",
                courseId = "5ap_jobs_travel",
                titleAr = "الوظائف الممتعة والمهن في المستقبل (Jobs & Occupations)",
                titleFr = "Métiers et Professions",
                contentAr = "في السنة الخامسة، نطمح دائماً لمستقبل زاهر! لنتعلم أسماء المهن والمهارات بالإنجليزية:\n\n" +
                        "1. المهن الرائعة (Jobs):\n" +
                        "- Teacher (تيشر) = معلم/أستاذ 👨‍🏫\n" +
                        "- Doctor (دكتور) = طبيب 👨‍⚕️\n" +
                        "- Pilot (بايلت) = طيار 👨‍✈️\n" +
                        "- Firefighter (فايرفايتر) = إطفائي 👨‍🚒\n" +
                        "- Farmer (فارمر) = فلاح / مزارع 👨‍🌾\n" +
                        "- Police officer (بوليس أوفيسر) = شرطي 👮\n" +
                        "- Nurse (نيرس) = ممرضة 👩‍⚕️\n" +
                        "- Dentist (دنتيست) = طبيب الأسنان 🦷\n\n" +
                        "2. التعبير عن الحلم والمهنة المستهدفة:\n" +
                        "- What do you want to be in the future? = ماذا تريد أن تكون في المستقبل؟ 🤔\n" +
                        "- I want to be a doctor to help sick people. (أريد أن أكون طبيباً لأساعد المرضى) 👨‍⚕️❤️\n" +
                        "- My teacher is very kind. (معلمتي طيبة جداً) 👩‍🏫",
                contentFr = "En 5ème année, nous rêvons tous de notre futur métier ! Découvrons les professions en anglais :\n\n" +
                        "1. Les Métiers (Jobs / Occupations) :\n" +
                        "- Teacher = Enseignant / Enseignante / Maître 👨‍🏫\n" +
                        "- Doctor = Médecin / Docteur 👨‍⚕️\n" +
                        "- Pilot = Pilote d'avion 👨‍✈️\n" +
                        "- Firefighter = Pompier 👨‍🚒\n" +
                        "- Farmer = Agriculteur / Fermier 👨‍🌾\n" +
                        "- Police officer = Agent de police 👮\n" +
                        "- Nurse = Infirmier / Infirmière 👩‍⚕️\n" +
                        "- Dentist = Dentiste 🦷\n\n" +
                        "2. Parler de son avenir :\n" +
                        "- What do you want to be in the future? = Que veux-tu faire plus tard ? 🤔\n" +
                        "- I want to be a doctor to help sick people. = Je veux être médecin pour aider les malades. 👨‍⚕️❤️\n" +
                        "- My teacher is very kind. = Mon enseignant(e) est très gentil(le). 👩‍🏫",
                order = 1
            ),
            Lesson(
                id = "5ap_jobs_travel_l2",
                courseId = "5ap_jobs_travel",
                titleAr = "السفر ووسائل النقل والمدن الجزائرية (Travel, Transport & Cities)",
                titleFr = "Voyages, Transports et Algérie",
                contentAr = "بلدنا الجزائر هو بلد المليون ونصف المليون شهيد، غني بالسياحة والمدن الجميلة! لنتعلم السفر بالإنجليزية:\n\n" +
                        "1. وسائل النقل المريحة (Means of Transport):\n" +
                        "- Plane (بلين) = طائرة ✈️\n" +
                        "- Train (ترين) = قطار 🚆\n" +
                        "- Bus (باص) = حافلة 🚌\n" +
                        "- Car (كار) = سيارة 🚗\n" +
                        "- Ship (شيب) = سفينة 🚢\n" +
                        "- Taxi (تاكسي) = سيارة أجرة 🚕\n\n" +
                        "2. مدن الجزائر الرائعة (Beautiful Algerian Cities):\n" +
                        "- Algiers (الجزائر العاصمة) = عاصمة البلد المستغرة.\n" +
                        "- Oran (وهران) = الباهية الجميلة غرباً.\n" +
                        "- Constantine (قسنطينة) = مدينة الجسور المعلقة شرقاً.\n" +
                        "- Ghardaia (غرداية) = لؤلؤة الواحات في الصحراء.\n\n" +
                        "3. التعبير عن وسيلة السفر:\n" +
                        "- How do you go to Oran? = كيف تذهب إلى وهران؟\n" +
                        "- We travel to Oran by train. (نسافر إلى وهران بالقطار) 🚆🌊",
                contentFr = "Notre beau pays l'Algérie possède de sublimes paysages et villes ! Apprenons le voyage en anglais :\n\n" +
                        "1. Moyens de Transport (Transport) :\n" +
                        "- Plane = Avion ✈️\n" +
                        "- Train = Train 🚆\n" +
                        "- Bus = Bus / Autocar 🚌\n" +
                        "- Car = Voiture 🚗\n" +
                        "- Ship = Bateau / Navire 🚢\n" +
                        "- Taxi = Taxi 🚕\n\n" +
                        "2. Les Belles Villes Algériennes (Algerian Cities) :\n" +
                        "- Algiers = Alger, la belle capitale d'Algérie.\n" +
                        "- Oran = Oran, El Bahia, à l'ouest.\n" +
                        "- Constantine = Constantine, la ville des ponts suspendus à l'est.\n" +
                        "- Ghardaia = Ghardaïa, la merveilleuse oasis du Sahara.\n\n" +
                        "3. Décrire son voyage :\n" +
                        "- How do you go to Oran? = Comment vas-tu à Oran ?\n" +
                        "- We travel to Oran by train. = Nous voyageons à Oran en train. 🚆🌊",
                order = 2
            ),

            // ================= 5AP ANIMALS, HEALTH & SHOPPING COURSES =================
            Lesson(
                id = "5ap_animals_shopping_l1",
                courseId = "5ap_animals_shopping",
                titleAr = "الحيوانات البرية والأليفة (Wild & Domestic Animals)",
                titleFr = "Les Animaux et Habitats",
                contentAr = "الجزائر غنية بحياة طبيعية خلابة، لنتعرف على الحيوانات بالإنجليزية:\n\n" +
                        "1. حيوانات الجزائر والصحراء (Animals & Icons):\n" +
                        "- Fennec fox (فنك فوكس) = ثعلب الفنك الصغير (رمز وطني) 🦊🇩🇿\n" +
                        "- Camel (كامل) = الجمل وسفينة الصحراء 🐪\n" +
                        "- Lion (لاين) = الأسد ملك الغابة 🦁\n" +
                        "- Elephant (إيليفنت) = الفيل الضخم 🐘\n" +
                        "- Gazelle (غزال) = الغزال الرشيق 🦌\n" +
                        "- Sheep (شيب) = الخروف 🐑\n" +
                        "- Cow (كاو) = البقرة 🐄\n" +
                        "- Cat (كات) = القطة 🐱 / Dog (دوغ) = الكلب 🐶\n\n" +
                        "2. بيئة الحيوان وتواجده:\n" +
                        "- Where does the camel live? = أين يعيش الجمل؟ 🤔\n" +
                        "- It lives in the Sahara desert. (إنه يعيش في الصحراء الكبرى) 🏜️",
                contentFr = "L'Algérie possède une faune admirable ! Découvrons le nom des animaux en anglais :\n\n" +
                        "1. Les Animaux Utiles & Sauvages (Animals) :\n" +
                        "- Fennec fox = Le fennec, petit renard du désert (emblème national) 🦊🇩🇿\n" +
                        "- Camel = Le chameau / dromadaire 🐪\n" +
                        "- Lion = Le lion, roi de la jungle 🦁\n" +
                        "- Elephant = L'éléphant géant 🐘\n" +
                        "- Gazelle = La gazelle rapide 🦌\n" +
                        "- Sheep = Le mouton 🐑\n" +
                        "- Cow = La vache 🐄\n" +
                        "- Cat = Le chat 🐱 / Dog = Le chien 🐶\n\n" +
                        "2. Habiter dans son élément naturel :\n" +
                        "- Where does the camel live? = Où vit le chameau ? 🤔\n" +
                        "- It lives in the Sahara desert. = Il vit dans le désert du Sahara. 🏜️",
                order = 1
            ),
            Lesson(
                id = "5ap_animals_shopping_l2",
                courseId = "5ap_animals_shopping",
                titleAr = "النظافة الشخصية والمحافظة على صحتي (Hygiene & Keeping Fit)",
                titleFr = "Hygiène et Bonne Santé",
                contentAr = "النظافة من الإيمان، والجسد الصحي يمنحنا القوة! لنتعلم قواعد الصحة بالإنجليزية:\n\n" +
                        "1. أدوات النظافة اليومية (Hygiene kit):\n" +
                        "- Soap (سوب) = صابون 🧼\n" +
                        "- Toothbrush (توث براش) = فرشاة الأسنان 🪥\n" +
                        "- Toothpaste (توث بايست) = معجون الأسنان 🦷\n" +
                        "- Water (واتر) = ماء نقي 💧\n" +
                        "- Comb (كوم) = مشط الشعر 🪮\n\n" +
                        "2. عادات صحية يومية أساسية (Healthy Habits):\n" +
                        "- Wash your hands! (اغسل يديك بالصابون!) 🧼👐\n" +
                        "- Brush your teeth! (نظف أسنانك!) 🦷✨\n" +
                        "- Eat fruits and vegetables! (تناول الخضر والفواكه الطازجة!)\n" +
                        "- Sleep early and exercise! (نم باكراً وتمرن جيداً!) 🏃‍♂️🛌",
                contentFr = "La propreté et l'hygiène garantissent un corps énergique ! Découvrons les bases de la santé :\n\n" +
                        "1. Ma trousse d'hygiène (Hygiene Objects) :\n" +
                        "- Soap = Savon 🧼\n" +
                        "- Toothbrush = Brosse à dents 🪥\n" +
                        "- Toothpaste = Dentifrice 🦷\n" +
                        "- Water = Eau pure 💧\n" +
                        "- Comb = Peigne 🪮\n\n" +
                        "2. Gestes de santé au quotidien (Healthy Habits) :\n" +
                        "- Wash your hands! = Lave tes mains ! 🧼👐\n" +
                        "- Brush your teeth! = Brosse tes dents ! 🦷✨\n" +
                        "- Eat fruits and vegetables! = Mange des fruits et des légumes !\n" +
                        "- Sleep early and exercise! = Dors tôt et fais de l'exercice ! 🏃‍♂️🛌",
                order = 2
            ),
            Lesson(
                id = "5ap_animals_shopping_l3",
                courseId = "5ap_animals_shopping",
                titleAr = "التسوق والشراء من السوق (Shopping & Money)",
                titleFr = "Faire les Courses et Shopping",
                contentAr = "عند خروجي لشراء ملابس أو طعام لذيذ، كيف أتحدث بالإنجليزية في المتجر؟ لنكتشف:\n\n" +
                        "1. كلمات السوق والمال (Market vocabulary):\n" +
                        "- Market (ماركت) = السوق / المتجر 🛒\n" +
                        "- Shopkeeper (شوب كيبير) = صاحب المحل / البائع 👨‍💼\n" +
                        "- Price (برايس) = السعر 🏷️\n" +
                        "- Money / Cash (موني) = نقود / أموال 💵\n" +
                        "- Algerian Dinar (ألجيريان دينار) = الدينار الجزائري (د.ج) 🇩🇿\n\n" +
                        "2. كيف نسأل عن الأسعار بذكاء:\n" +
                        "- How much is this apple? = كم سعر هذه التفاحة؟ 🍎🤔\n" +
                        "- It is 50 Algerian Dinars. = سعرها خمسون ديناراً جزائرياً.\n" +
                        "- Can I help you? = هل يمكنني مساعدتك؟ (يقولها البائع) 👨‍💼",
                contentFr = "Comment faire ses courses et demander poliment les prix au marché en anglais :\n\n" +
                        "1. Mots du Marché (Market & Money) :\n" +
                        "- Market = Le marché / Magasin 🛒\n" +
                        "- Shopkeeper = Marchand / Vendeur 👨‍💼\n" +
                        "- Price = Prix 🏷️\n" +
                        "- Money / Cash = De l'argent / Espèces 💵\n" +
                        "- Algerian Dinar = Le Dinar Algérien (DA) 🇩🇿\n\n" +
                        "2. Poser des questions de vente :\n" +
                        "- How much is this apple? = Combien coûte cette pomme ? 🍎🤔\n" +
                        "- It is 50 Algerian Dinars. = Elle fait 50 Dinars Algériens.\n" +
                        "- Can I help you? = Puis-je vous aider ? (dit le marchand) 👨‍💼",
                order = 3
            )
        )
        appDao.insertLessons(lessons)

        // Seed Quiz Questions
        val quizQuestions = listOf(
            // 3AP Basics Quiz
            QuizQuestion(
                id = "3ap_basics_q1",
                lessonId = "3ap_basics_l1",
                questionAr = "كيف نقول 'مرحباً' بالإنجليزية؟",
                questionFr = "Comment dit-on 'Bonjour' en anglais ?",
                option1Ar = "Hello",
                option1Fr = "Hello",
                option2Ar = "Goodbye",
                option2Fr = "Goodbye",
                option3Ar = "Thank you",
                option3Fr = "Thank you",
                option4Ar = "Please",
                option4Fr = "Please",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "3ap_basics_q2",
                lessonId = "3ap_basics_l1",
                questionAr = "ما هو الرد الصحيح عند السؤال: 'What is your name?'",
                questionFr = "Quelle est la bonne réponse à : 'What is your name?'",
                option1Ar = "My name is Yacine.",
                option1Fr = "My name is Yacine.",
                option2Ar = "I am fine.",
                option2Fr = "I am fine.",
                option3Ar = "Hello!",
                option3Fr = "Hello!",
                option4Ar = "Goodbye.",
                option4Fr = "Goodbye.",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "3ap_basics_l2_q1",
                lessonId = "3ap_basics_l2",
                questionAr = "من هو 'Father' بالإنجليزية؟",
                questionFr = "Qui désigne le mot 'Father' ?",
                option1Ar = "الأب",
                option1Fr = "Le père",
                option2Ar = "الأم",
                option2Fr = "La mère",
                option3Ar = "الأخت",
                option3Fr = "La sœur",
                option4Ar = "الأخ",
                option4Fr = "Le frère",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "3ap_basics_l2_q2",
                lessonId = "3ap_basics_l2",
                questionAr = "ما معنى كلمة 'Friend'؟",
                questionFr = "Que signifie le mot 'Friend' ?",
                option1Ar = "صديق",
                option1Fr = "Ami(e)",
                option2Ar = "جد",
                option2Fr = "Grand-père",
                option3Ar = "معلم",
                option3Fr = "Enseignant",
                option4Ar = "طبيب",
                option4Fr = "Docteur",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "3ap_basics_l3_q1",
                lessonId = "3ap_basics_l3",
                questionAr = "ما معنى عضو الجسم 'Hand'؟",
                questionFr = "Que signifie la partie du corps 'Hand' ?",
                option1Ar = "يد",
                option1Fr = "Main",
                option2Ar = "رأس",
                option2Fr = "Tête",
                option3Ar = "قدم",
                option3Fr = "Pied",
                option4Ar = "أنف",
                option4Fr = "Nez",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "3ap_basics_l3_q2",
                lessonId = "3ap_basics_l3",
                questionAr = "ما هي التعليمة الصفية لـ 'Sit down!'؟",
                questionFr = "Que signifie l'instruction 'Sit down !' ?",
                option1Ar = "اجلس!",
                option1Fr = "Assieds-toi !",
                option2Ar = "قِف!",
                option2Fr = "Lève-toi !",
                option3Ar = "استمع!",
                option3Fr = "Écoute !",
                option4Ar = "انظر!",
                option4Fr = "Regarde !",
                correctAnswerIndex = 0
            ),

            // 3AP School Quiz
            QuizQuestion(
                id = "4ap_school_q1", // Keep old legacy ID so old achievements load smoothly
                lessonId = "3ap_school_l1",
                questionAr = "ما هي 'Ruler' باللغة الإنجليزية؟",
                questionFr = "Que signifie le mot 'Ruler' en français ?",
                option1Ar = "مسطرة",
                option1Fr = "Règle",
                option2Ar = "ممحاة",
                option2Fr = "Gomme",
                option3Ar = "قلم",
                option3Fr = "Stylo",
                option4Ar = "حقيبة",
                option4Fr = "Cartable",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "3ap_school_l1_q2",
                lessonId = "3ap_school_l1",
                questionAr = "أي من الأدوات نستخدمه لكتابة الفروض والدروس بالرصاص؟",
                questionFr = "Lequel sert à écrire et dessiner au graphite ?",
                option1Ar = "Pencil",
                option1Fr = "Pencil",
                option2Ar = "Eraser",
                option2Fr = "Eraser",
                option3Ar = "Ruler",
                option3Fr = "Ruler",
                option4Ar = "Desk",
                option4Fr = "Desk",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "3ap_school_l2_q1",
                lessonId = "3ap_school_l2",
                questionAr = "ما هو معنى اللون 'Red'؟",
                questionFr = "Que signifie la couleur 'Red' ?",
                option1Ar = "أحمر",
                option1Fr = "Rouge",
                option2Ar = "أزرق",
                option2Fr = "Bleu",
                option3Ar = "أخضر",
                option3Fr = "Vert",
                option4Ar = "أصفر",
                option4Fr = "Jaune",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "3ap_school_l2_q2",
                lessonId = "3ap_school_l2",
                questionAr = "كيف نكتب العدد 'خمسة (5)' بالإنجليزية؟",
                questionFr = "Comment écrit-on le chiffre 'cinq (5)' ?",
                option1Ar = "Five",
                option1Fr = "Five",
                option2Ar = "Three",
                option2Fr = "Three",
                option3Ar = "Two",
                option3Fr = "Two",
                option4Ar = "Ten",
                option4Fr = "Ten",
                correctAnswerIndex = 0
            ),

            // 4AP Family & Friends Quiz
            QuizQuestion(
                id = "4ap_family_friends_l1_q1",
                lessonId = "4ap_family_friends_l1",
                questionAr = "ما معنى الصفة 'Tall'؟",
                questionFr = "Que signifie l'adjectif 'Tall' ?",
                option1Ar = "طويل القامة",
                option1Fr = "Grand de taille",
                option2Ar = "قصير القامة",
                option2Fr = "Petit de taille",
                option3Ar = "سمين جداً",
                option3Fr = "Fort/Gros",
                option4Ar = "شاب صغير",
                option4Fr = "Jeune",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "4ap_family_friends_l1_q2",
                lessonId = "4ap_family_friends_l1",
                questionAr = "عكس كلمة 'Small' (صغير) هو:",
                questionFr = "L'opposé de 'Small' (petit) est :",
                option1Ar = "Big",
                option1Fr = "Big",
                option2Ar = "Thin",
                option2Fr = "Thin",
                option3Ar = "Short",
                option3Fr = "Short",
                option4Ar = "Young",
                option4Fr = "Young",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "4ap_family_friends_l2_q1",
                lessonId = "4ap_family_friends_l2",
                questionAr = "ما معنى لباس القدمين 'Shoes'؟",
                questionFr = "Que signifie le mot 'Shoes' ?",
                option1Ar = "حذاء",
                option1Fr = "Chaussures",
                option2Ar = "فستان",
                option2Fr = "Robe",
                option3Ar = "سروال",
                option3Fr = "Pantalon",
                option4Ar = "قبعة اللعب",
                option4Fr = "Casquette",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "4ap_family_friends_l2_q2",
                lessonId = "4ap_family_friends_l2",
                questionAr = "ما هي 'Dress' باللغة الإنجليزية؟",
                questionFr = "Que signifie le vêtement 'Dress' ?",
                option1Ar = "فستان",
                option1Fr = "Robe",
                option2Ar = "قميص",
                option2Fr = "Chemise",
                option3Ar = "معطف",
                option3Fr = "Veste",
                option4Ar = "جوارب دافئة",
                option4Fr = "Chaussettes",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "4ap_family_friends_l3_q1",
                lessonId = "4ap_family_friends_l3",
                questionAr = "أين نقوم بطهي الطعام اللذيذ بالمنزل؟",
                questionFr = "Dans quelle pièce prépare-t-on les bons petits plats ?",
                option1Ar = "In the kitchen",
                option1Fr = "In the kitchen",
                option2Ar = "In the bedroom",
                option2Fr = "In the bedroom",
                option3Ar = "In the bathroom",
                option3Fr = "In the bathroom",
                option4Ar = "In the garage",
                option4Fr = "In the garage",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "4ap_family_friends_l3_q2",
                lessonId = "4ap_family_friends_l3",
                questionAr = "ما هي 'Bedroom'؟",
                questionFr = "Quelle pièce est appelée 'Bedroom' ?",
                option1Ar = "غرفة النوم",
                option1Fr = "Chambre à coucher",
                option2Ar = "غرفة المعيشة",
                option2Fr = "Salon",
                option3Ar = "الحديقة",
                option3Fr = "Jardin",
                option4Ar = "صالة الطعام",
                option4Fr = "Salle à manger",
                correctAnswerIndex = 0
            ),

            // 4AP Food & Sports Quiz
            QuizQuestion(
                id = "4ap_food_sports_l1_q1",
                lessonId = "4ap_food_sports_l1",
                questionAr = "ما معنى الفاكهة الجزائرية المباركة الشهيرة 'Dates'؟",
                questionFr = "Que désigne le fruit savoureux 'Dates' ?",
                option1Ar = "التمر",
                option1Fr = "Les dattes",
                option2Ar = "التفاح",
                option2Fr = "Les pommes",
                option3Ar = "العنب",
                option3Fr = "Le raisin",
                option4Ar = "العسل",
                option4Fr = "Le miel",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "4ap_food_q1", // Legacy ID
                lessonId = "4ap_food_sports_l1",
                questionAr = "ما هو معنى 'Milk'؟",
                questionFr = "Que signifie le mot 'Milk' ?",
                option1Ar = "الحليب",
                option1Fr = "Le lait",
                option2Ar = "التفاحة",
                option2Fr = "La pomme",
                option3Ar = "الماء",
                option3Fr = "L'eau",
                option4Ar = "العسل",
                option4Fr = "Le miel",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "4ap_food_sports_l2_q1",
                lessonId = "4ap_food_sports_l2",
                questionAr = "ما هي الرياضة الأكثر شعبية بالجزائر: 'Football'؟",
                questionFr = "Quel est le sport très célèbre appelé 'Football' ?",
                option1Ar = "كرة القدم",
                option1Fr = "Le football",
                option2Ar = "كرة السلة",
                option2Fr = "Le basketball",
                option3Ar = "السباحة",
                option3Fr = "La natation",
                option4Ar = "التنس",
                option4Fr = "Le tennis",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "4ap_food_sports_l2_q2",
                lessonId = "4ap_food_sports_l2",
                questionAr = "ما هي لعبة الطائرة الورقية بالإنجليزية؟",
                questionFr = "Comment appelle-t-on le 'Cerf-volant' ?",
                option1Ar = "Kite",
                option1Fr = "Kite",
                option2Ar = "Doll",
                option2Fr = "Doll",
                option3Ar = "Robot",
                option3Fr = "Robot",
                option4Ar = "Bike",
                option4Fr = "Bike",
                correctAnswerIndex = 0
            ),

            // 5AP Jobs & Travel Quiz
            QuizQuestion(
                id = "5ap_jobs_travel_l1_q1",
                lessonId = "5ap_jobs_travel_l1",
                questionAr = "من هو الشخص الذي يعالج المرضى بالعيادة 'Doctor'؟",
                questionFr = "Quelle profession soigne les malades à l'hôpital ?",
                option1Ar = "الطبيب",
                option1Fr = "Le docteur / médecin",
                option2Ar = "المعلم",
                option2Fr = "L'enseignant",
                option3Ar = "الفلاح",
                option3Fr = "L'agriculteur",
                option4Ar = "الطيار",
                option4Fr = "Le pilote",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "5ap_jobs_travel_l1_q2",
                lessonId = "5ap_jobs_travel_l1",
                questionAr = "ما معنى مهنة 'Farmer'؟",
                questionFr = "Qui est désigné par le mot 'Farmer' ?",
                option1Ar = "فلاح / مزارع",
                option1Fr = "Agriculteur / Fermier",
                option2Ar = "طيار",
                option2Fr = "Pilote",
                option3Ar = "شرطي",
                option3Fr = "Agent de police",
                option4Ar = "طبيب أسنان",
                option4Fr = "Dentiste",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "5ap_algeria_q1", // Legacy ID
                lessonId = "5ap_jobs_travel_l2",
                questionAr = "ما هي عاصمة الجزائر باللغة الإنجليزية؟",
                questionFr = "Quelle est la capitale de l'Algérie en anglais ?",
                option1Ar = "Algiers",
                option1Fr = "Algiers",
                option2Ar = "Oran",
                option2Fr = "Oran",
                option3Ar = "Constantine",
                option3Fr = "Constantine",
                option4Ar = "London",
                option4Fr = "London",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "5ap_jobs_travel_l2_q2",
                lessonId = "5ap_jobs_travel_l2",
                questionAr = "أي من وسائل النقل التالية تجري فوق السكة الحديدية؟",
                questionFr = "Lequel roule sur les rails métalliques ?",
                option1Ar = "Train",
                option1Fr = "Train",
                option2Ar = "Plane",
                option2Fr = "Plane",
                option3Ar = "Bus",
                option3Fr = "Bus",
                option4Ar = "Car",
                option4Fr = "Car",
                correctAnswerIndex = 0
            ),

            // 5AP Animals & Shopping Quiz
            QuizQuestion(
                id = "5ap_animals_shopping_l1_q1",
                lessonId = "5ap_animals_shopping_l1",
                questionAr = "ما هو الحيوان البري الصغير الذي يمثل رمزاً وطنياً للجزائر؟",
                questionFr = "Quel petit renard sauvage du désert est l'emblème national d'Algérie ?",
                option1Ar = "Fennec fox",
                option1Fr = "Fennec fox",
                option2Ar = "Camel",
                option2Fr = "Camel",
                option3Ar = "Lion",
                option3Fr = "Lion",
                option4Ar = "Elephant",
                option4Fr = "Elephant",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "5ap_animals_shopping_l1_q2",
                lessonId = "5ap_animals_shopping_l1",
                questionAr = "أين يعيش الجمل 'Camel' سفينة الصحراء؟",
                questionFr = "Dans quel milieu écologique vit le chameau ?",
                option1Ar = "In the Sahara desert",
                option1Fr = "In the Sahara desert",
                option2Ar = "In the forest",
                option2Fr = "In the forest",
                option3Ar = "In the ocean",
                option3Fr = "In the ocean",
                option4Ar = "In the sky",
                option4Fr = "In the sky",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "5ap_animals_shopping_l2_q1",
                lessonId = "5ap_animals_shopping_l2",
                questionAr = "بماذا يجب تنظيف أسناننا يومياً للمحافظة عليها من السوس؟",
                questionFr = "Avec quoi faut-il régulièrement se laver les dents ?",
                option1Ar = "Toothbrush and toothpaste",
                option1Fr = "Toothbrush and toothpaste",
                option2Ar = "Soap and comb",
                option2Fr = "Soap and comb",
                option3Ar = "Water only",
                option3Fr = "Water only",
                option4Ar = "A pencil and book",
                option4Fr = "A pencil and book",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "5ap_env_q1", // Legacy ID
                lessonId = "5ap_animals_shopping_l2",
                questionAr = "النظافة تحمي صحتنا! أكمل العبارة المهمة: '... is life!'",
                questionFr = "La propreté protège la santé ! Complète : '... is life!'",
                option1Ar = "Water",
                option1Fr = "Water",
                option2Ar = "Chocolate",
                option2Fr = "Chocolate",
                option3Ar = "Ice",
                option3Fr = "Ice",
                option4Ar = "Trash",
                option4Fr = "Trash",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "5ap_animals_shopping_l3_q1",
                lessonId = "5ap_animals_shopping_l3",
                questionAr = "كيف نسأل بالإنجليزية عن سعر وحساب السلع بالمتجر؟",
                questionFr = "Quelle phrase utilise-t-on pour s'informer d'un prix ?",
                option1Ar = "How much is it?",
                option1Fr = "How much is it?",
                option2Ar = "What is your name?",
                option2Fr = "What is your name?",
                option3Ar = "How are you?",
                option3Fr = "How are you?",
                option4Ar = "Where is the kitchen?",
                option4Fr = "Where is the kitchen?",
                correctAnswerIndex = 0
            ),
            QuizQuestion(
                id = "5ap_animals_shopping_l3_q2",
                lessonId = "5ap_animals_shopping_l3",
                questionAr = "ما معنى العملة الوطنية للجزائر بالإنجليزية 'Algerian Dinar'؟",
                questionFr = "Que signifie la devise 'Algerian Dinar' ?",
                option1Ar = "الدينار الجزائري",
                option1Fr = "Le Dinar Algérien",
                option2Ar = "دولار أمريكي",
                option2Fr = "Dollar Américain",
                option3Ar = "اليورو الأوروبي",
                option3Fr = "Euro Européen",
                option4Ar = "الذهب الخالص",
                option4Fr = "De l'or pur",
                correctAnswerIndex = 0
            )
        )
        appDao.insertQuizQuestions(quizQuestions)

        // Seed a default student profile (Grade: 3AP)
        appDao.insertUserProfile(
            UserProfile(
                name = "Yacine Alilou",
                grade = "3AP",
                xp = 60, // starts with some XP
                streak = 3, // 3-day streak
                level = 1,
                badgesString = "WELCOME_BADGE"
            )
        )

        // Seed default educator feedback for English in Primary School
        val initialFeedbacks = listOf(
            EducatorFeedback(
                textAr = "ياسين يبدي اهتماماً كبيراً بتعلم الإنجليزية. نطق الحروف ممتاز ومخارج الأصوات لديه ممتازة جداً.",
                textFr = "Yacine montre un grand intérêt pour l'anglais. Sa prononciation de l'alphabet est excellente !",
                date = "20/05/2026 14:30",
                author = "Mrs. Mansouri",
                targetSubject = "English (3AP)"
            ),
            EducatorFeedback(
                textAr = "أداء رائع ومبهر في كتابة وقراءة الألوان والأعداد البسيطة باللغة الإنجليزية. بالتوفيق دائماً.",
                textFr = "Magnifique maîtrise de l'écriture des couleurs et des nombres simples en anglais. Bravo !",
                date = "18/05/2026 10:15",
                author = "Mrs. Mansouri",
                targetSubject = "English (3AP)"
            )
        )
        for (feedback in initialFeedbacks) {
            appDao.insertFeedback(feedback)
        }
    }
}

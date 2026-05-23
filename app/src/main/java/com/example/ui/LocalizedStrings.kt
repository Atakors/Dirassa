package com.example.ui

import androidx.compose.ui.unit.LayoutDirection

enum class AppLanguage(val code: String, val displayName: String, val layoutDirection: LayoutDirection) {
    ARABIC("ar", "العربية (RTL)", LayoutDirection.Rtl),
    FRENCH("fr", "Français (LTR)", LayoutDirection.Ltr);

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.find { it.code == code } ?: ARABIC
        }
    }
}

object LocalizedStrings {
    private val arMap = mapOf(
        "app_title" to "منصة دراسة ديزد 🇩🇿",
        "courses_tab" to "الدروس والمراجعة",
        "leaderboard_tab" to "لوحة الترتيب",
        "educator_tab" to "تقرير المعلم للأولياء",
        "profile_tab" to "الملف الشخصي والضبط",
        
        "welcome" to "مرحباً بك مجدداً،",
        "level" to "المستوى",
        "xp" to "نقطة خبرة XP",
        "streak_format" to "سلسلة %d أيام متتالية 🔥",
        "completed_count" to "الدروس المنجزة: %d/%d",
        "quiz_score_format" to "نتيجة الاختبار: %d%%",
        "grade_selection" to "اختر مرحلتك التعليمية:",
        "grade_3ap" to "السنة الثالثة ابتدائي (3AP)",
        "grade_4ap" to "السنة الرابعة ابتدائي (4AP)",
        "grade_5ap" to "السنة الخامسة ابتدائي (5AP)",
        "lesson_details" to "تفاصيل الدرس العلمي",
        "back_to_courses" to "الرجوع للرئيسية",
        "mark_read" to "تم استيعاب وفهم الدرس (+15 XP)",
        "lesson_completed" to "لقد درست هذا الدرس بنجاح!",
        "quiz_title" to "اختبار الفهم والتقييم 🎯",
        "take_quiz" to "ابدأ اختبار الدرس",
        "question_count" to "السؤال %d من %d",
        "submit_answer" to "تأكيد الإجابة",
        "next_question" to "السؤال الموالي",
        "quiz_results" to "نتائج تقييمك الذاتي",
        "quiz_success" to "عمل رائع! مبروك النجاح!",
        "quiz_fail" to "يمكنك المحاولة مجدداً لتحسين نتيجتك وحصد المزيد من النقاط.",
        "xp_earned" to "حصلت على %d XP نقطة خبرة جديدة!",
        "restart_quiz" to "إعادة المحاولة",
        "finish_quiz" to "إنهاء الاختبار والعودة",
        
        "leaderboard_title" to "لوحة الترتيب - المتفوقين في الجزائر 🏆",
        "leaderboard_subtitle" to "تنافس مع طلاب الجزائر واكسب الأوسمة ونقاط الخبرة يومياً!",
        "rank" to "الترتيب",
        "student" to "الطالب",
        
        "badges_title" to "أوسمة التميز المكتسبة 🌟",
        "badge_welcome_title" to "وسام الانطلاقة الأولى",
        "badge_welcome_desc" to "مرحباً بك في أكاديمية دراسة! خطوت خطوتك الأولى نحو النجاح.",
        "badge_lvl2_title" to "الطالب المجتهد (المستوى 2+)",
        "badge_lvl2_desc" to "أثبتت جدارتك بتجاوز مائة نقطة خبرة والوصول للمستوى الثاني.",
        "badge_perfect_title" to "العلامة الكاملة 10/10",
        "badge_perfect_desc" to "تحصلت على نسبة 100% في أحد اختبارات الفهم الذاتي.",
        "badge_streak_title" to "المثابر المحترف",
        "badge_streak_desc" to "حافظت على سلسلة تعلم متتالية لأكثر من ثلاثة أيام.",

        "educator_title" to "تقرير متابعة المعلم والأولياء 📊",
        "educator_subtitle" to "تشخيص مفصل للمستوى الدراسي، الأهداف التعليمية، وملاحظات الأساتذة لضمان التميز.",
        "student_summary" to "ملخص التقدم الحالي للطالب:",
        "overall_progress" to "نسبة إتمام المنهج الإجمالية",
        "add_recommendation" to "إضافة ملاحظة توجيهية جديدة (خاص بالمعلمين):",
        "input_rec_placeholder" to "اكتب توجيهاً دراسياً أو تقييماً للطالب هنا...",
        "input_rec_subject" to "اسم المادة الموجهة (طاقة، ميكانيك، شعر الثورة...)",
        "submit_rec" to "حفظ الملاحظة التوجيهية",
        "no_feedback_yet" to "لا توجد ملاحظات توجيهية محفوظة حالياً من الأساتذة.",
        "author_title" to "بواسطة الأستاذ:",
        "recommendations_list" to "سجل ومتابعة ملاحظات الأساتذة والأولياء:",
        "offline_alert" to "وضع عدم الاتصال: التطبيق يعمل بكامل كفاءته أوفلاين لحفظ بياناتك محلياً! 📶💾",

        "select_language" to "اختر لغة واجهة التطبيق:",
        "change_profile" to "تعديل اسم الطالب والمرحلة:",
        "student_name" to "اسم الطالب الكامل:",
        "save_changes" to "حفظ التغييرات",
        "stats" to "حصيلة نشاطك الكلية",
        
        "google_sheets_title" to "مزامنة التقدم مع Google Sheets 📁",
        "google_sheets_subtitle" to "تصدير تقدم الطلاب، علامات الاختبارات، وملاحظات الأولياء والمعلمين مباشرة إلى جداول وجداول بيانات Google Sheets السحابية بكل سهولة للتتبع المباشر!",
        "sheets_status_connected" to "متصل بـ Google Sheets بنجاح ✅",
        "sheets_status_disconnected" to "غير متصل (اضغط للمزامنة وربط الحساب) ❌",
        "sheets_sync_now" to "مزامنة وتصدير التقدم الآن 🔄",
        "sheets_last_sync" to "آخر مزامنة ناجحة: %s",
        "sheets_spreadsheet_name" to "اسم جدول البيانات: %s",
        "sheets_sync_success" to "تمت المزامنة بنجاح! تم حفظ التقدم في Google Sheets.",
        "sheets_sync_error" to "تنبيه: تعذر إرسال البيانات لجداول Google بالكامل. تم التخزين الاحتياطي محلياً."
    )

    private val frMap = mapOf(
        "app_title" to "Plateforme Dirassa DZ 🇩🇿",
        "courses_tab" to "Cours & Révisions",
        "leaderboard_tab" to "Classement",
        "educator_tab" to "Rapport d'Éducateur",
        "profile_tab" to "Profil & Paramètres",
        
        "welcome" to "Ravi de vous revoir,",
        "level" to "Niveau",
        "xp" to "Points d'XP",
        "streak_format" to "Série de %d jours d'affilée 🔥",
        "completed_count" to "Syllabus complété : %d/%d",
        "quiz_score_format" to "Score du quiz : %d%%",
        "grade_selection" to "Sélectionnez votre niveau scolaire :",
        "grade_3ap" to "3ème Année Primaire (3AP)",
        "grade_4ap" to "4ème Année Primaire (4AP)",
        "grade_5ap" to "5ème Année Primaire (5AP)",
        "lesson_details" to "Détail de la leçon scientifique",
        "back_to_courses" to "Retour aux cours",
        "mark_read" to "Marquer la leçon comme comprise (+15 XP)",
        "lesson_completed" to "Félicitations ! Vous avez étudié cette leçon.",
        "quiz_title" to "Quiz de validation des acquis 🎯",
        "take_quiz" to "Commencer le quiz de la leçon",
        "question_count" to "Question %d sur %d",
        "submit_answer" to "Soumettre l'adresse",
        "next_question" to "Question Suivante",
        "quiz_results" to "Résultat de votre Auto-évaluation",
        "quiz_success" to "Excellent travail ! Épreuve réussie !",
        "quiz_fail" to "Vous pouvez réessayer pour améliorer votre score et obtenir plus de points.",
        "xp_earned" to "Vous avez obtenu +%d XP points d'expérience !",
        "restart_quiz" to "Réessayer le quiz",
        "finish_quiz" to "Terminer et retourner aux cours",
        
        "leaderboard_title" to "Classement National Al-Moutafawiq 🏆",
        "leaderboard_subtitle" to "Mesurez-vous aux élèves d'Algérie et débloquez de superbes insignes de réussite !",
        "rank" to "Rang",
        "student" to "Élève (Wilaya)",
        
        "badges_title" to "Vos Insignes de Réussite Débloqués 🌟",
        "badge_welcome_title" to "Insigne de Bienvenue",
        "badge_welcome_desc" to "Bienvenue sur l'évaluation d'anglais primaire ! Apprenez l'anglais facilement.",
        "badge_lvl2_title" to "Élève Actif (Niveau 2+)",
        "badge_lvl2_desc" to "Vous avez accumulé plus de 100 XP d'apprentissage rigoureux.",
        "badge_perfect_title" to "Note Maximale 10/10",
        "badge_perfect_desc" to "Obtenu en décrochant un score parfait de 100% à l'un de nos quiz de module.",
        "badge_streak_title" to "Insigne de Persévérance",
        "badge_streak_desc" to "Maintenu une assiduité quotidienne d'apprentissage de 3 jours ou plus.",

        "educator_title" to "Rapport d'Assiduité pour l'Éducateur 📊",
        "educator_subtitle" to "Diagnostic pédagogique approfondi, taux d'accomplissement et conseils d'enseignants pour garantir l'excellence.",
        "student_summary" to "Résumé d'avancement de l'élève :",
        "overall_progress" to "Taux d'achèvement global du programme",
        "add_recommendation" to "Ajouter un conseil d'enseignant (Réservé aux enseignants) :",
        "input_rec_placeholder" to "Saisissez vos recommandations d'apprentissage ou d'orientation...",
        "input_rec_subject" to "Matière concernée (Maths, Physique, Histoire algérienne...)",
        "submit_rec" to "Enregistrer le conseil",
        "no_feedback_yet" to "Aucun commentaire pédagogique enregistré par les enseignants.",
        "author_title" to "Par l'enseignant :",
        "recommendations_list" to "Historique des évaluations et conseils formateurs :",
        "offline_alert" to "Mode Hors-ligne : L'application fonctionne 100% localement sans connexion requise ! 📶💾",

        "select_language" to "Choisissez la langue de l'interface :",
        "change_profile" to "Modifier le profil de l'élève :",
        "student_name" to "Nom complet de l'élève :",
        "save_changes" to "Enregistrer le profil",
        "stats" to "Statistiques globales d'assiduité",
        
        "google_sheets_title" to "Synchro Google Sheets 📁",
        "google_sheets_subtitle" to "Exportez en temps réel l'avancement de l'élève, ses badges d'XP, ses scores de quiz et les appréciations des tuteurs ou éducateurs sur Google Sheets !",
        "sheets_status_connected" to "Connecté à Google Sheets ✅",
        "sheets_status_disconnected" to "Hors ligne / Non synchronisé (Appuyez pour lier) ❌",
        "sheets_sync_now" to "Synchroniser et Exporter 🔄",
        "sheets_last_sync" to "Dernière synchro : %s",
        "sheets_spreadsheet_name" to "Nom du classeur : %s",
        "sheets_sync_success" to "Synchronisation réussie ! Classeur Google Sheets mis à jour.",
        "sheets_sync_error" to "Alerte : Impossible de mettre à jour Sheets. Sauvegardé localement."
    )

    fun getString(key: String, lang: AppLanguage): String {
        return if (lang == AppLanguage.ARABIC) {
            arMap[key] ?: key
        } else {
            frMap[key] ?: key
        }
    }
}

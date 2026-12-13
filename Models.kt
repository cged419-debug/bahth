package app.bahthtakharuj.kafeel

object AppConfig {
    const val SETUP_KEY = "kafeel-2026"
    const val UNI_NAME = "جامعة الكفيل"
    const val APP_NAME = "بحث تخرج"
    const val DOMAIN = "@bahth-takharuj.app"
    val CHAPTERS = listOf(
        "المقدمة", "مراجعة الأدبيات", "المنهجية", "جمع البيانات",
        "التحليل والنتائج", "المناقشة", "الخاتمة والتوصيات",
        "المراجع", "العرض التقديمي", "أخرى"
    )
    val PRIO_LABELS = mapOf("hi" to "عالية", "md" to "متوسطة", "lo" to "منخفضة")
    val STAT_LABELS = mapOf("todo" to "لم تبدأ", "doing" to "جاري العمل", "done" to "تم")
}

data class UserProfile(
    val uid: String = "",
    val code: String = "",
    val name: String = "",
    val role: String = "stu", // "sup" أو "stu"
    val active: Boolean = true,
    val color: Int = 0
)

data class SubTask(val title: String = "", val done: Boolean = false)

data class TaskItem(
    val id: String = "",
    val title: String = "",
    val desc: String = "",
    val chapter: String = "",
    val priority: String = "md",
    val status: String = "todo",
    val due: String = "",
    val created: Long = 0L,
    val doneAt: Long = 0L,
    val doneBy: String? = null,
    val approved: Boolean = false,
    val closed: Boolean = false,
    val assignees: Map<String, Long> = emptyMap(),
    val contrib: Set<String> = emptySet(),
    val subs: List<SubTask> = emptyList()
)

data class CommentItem(val id: String = "", val uid: String = "", val text: String = "", val t: Long = 0L)
data class ChatMessage(val id: String = "", val uid: String = "", val text: String = "", val t: Long = 0L)
data class NoticeItem(val id: String = "", val title: String = "", val text: String = "", val t: Long = 0L)
data class MeetingItem(val id: String = "", val title: String = "", val whenTime: Long = 0L, val place: String = "")
data class LinkItem(val id: String = "", val title: String = "", val url: String = "", val uid: String = "", val t: Long = 0L)
data class ActivityItem(val id: String = "", val text: String = "", val t: Long = 0L)
data class NotifItem(val id: String = "", val text: String = "", val t: Long = 0L, val read: Boolean = false)

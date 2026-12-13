package app.bahthtakharuj.kafeel

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraduationApp(
    auth: FirebaseAuth,
    db: FirebaseDatabase,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    var currentUser by remember { mutableStateOf(auth.currentUser) }
    var profile by remember { mutableStateOf<UserProfile?>(null) }
    var users by remember { mutableStateOf<Map<String, UserProfile>>(emptyMap()) }
    var tasks by remember { mutableStateOf<List<TaskItem>>(emptyList()) }
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var notices by remember { mutableStateOf<List<NoticeItem>>(emptyList()) }
    var meetings by remember { mutableStateOf<List<MeetingItem>>(emptyList()) }
    var links by remember { mutableStateOf<List<LinkItem>>(emptyList()) }
    var activity by remember { mutableStateOf<List<ActivityItem>>(emptyList()) }
    var notifs by remember { mutableStateOf<List<NotifItem>>(emptyList()) }
    var chatOpen by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(currentUser?.uid) {
        val uid = currentUser?.uid
        if (uid == null) {
            profile = null
            return@LaunchedEffect
        }
        db.getReference("users").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                val map = mutableMapOf<String, UserProfile>()
                snap.children.forEach { child ->
                    val k = child.key ?: return@forEach
                    val p = UserProfile(
                        uid = k,
                        code = child.child("code").getValue(String::class.java) ?: "",
                        name = child.child("name").getValue(String::class.java) ?: "عضو",
                        role = child.child("role").getValue(String::class.java) ?: "stu",
                        active = child.child("active").getValue(Boolean::class.java) ?: true,
                        color = child.child("color").getValue(Int::class.java) ?: 0
                    )
                    map[k] = p
                }
                users = map
                profile = map[uid]?.takeIf { it.active }
                if (map[uid]?.active == false) auth.signOut()
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        db.getReference("tasks").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                tasks = snap.children.mapNotNull { c ->
                    val id = c.key ?: return@mapNotNull null
                    val assignedMap = mutableMapOf<String, Long>()
                    c.child("assignees").children.forEach { a ->
                        a.key?.let { assignedMap[it] = a.getValue(Long::class.java) ?: 0L }
                    }
                    val contribSet = c.child("contrib").children.mapNotNull { it.key }.toSet()
                    val subsList = c.child("subs").children.mapNotNull { s ->
                        val t = s.child("t").getValue(String::class.java) ?: return@mapNotNull null
                        SubTask(t, s.child("d").getValue(Boolean::class.java) ?: false)
                    }
                    TaskItem(
                        id = id,
                        title = c.child("title").getValue(String::class.java) ?: "",
                        desc = c.child("desc").getValue(String::class.java) ?: "",
                        chapter = c.child("chapter").getValue(String::class.java) ?: "",
                        priority = c.child("priority").getValue(String::class.java) ?: "md",
                        status = c.child("status").getValue(String::class.java) ?: "todo",
                        due = c.child("due").getValue(String::class.java) ?: "",
                        created = c.child("created").getValue(Long::class.java) ?: 0L,
                        doneAt = c.child("doneAt").getValue(Long::class.java) ?: 0L,
                        doneBy = c.child("doneBy").getValue(String::class.java),
                        approved = c.child("approved").getValue(Boolean::class.java) ?: false,
                        closed = c.child("closed").getValue(Boolean::class.java) ?: false,
                        assignees = assignedMap,
                        contrib = contribSet,
                        subs = subsList
                    )
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        db.getReference("chat").limitToLast(200).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                messages = snap.children.mapNotNull { c ->
                    val id = c.key ?: return@mapNotNull null
                    ChatMessage(
                        id = id,
                        uid = c.child("uid").getValue(String::class.java) ?: "",
                        text = c.child("text").getValue(String::class.java) ?: "",
                        t = c.child("t").getValue(Long::class.java) ?: 0L
                    )
                }.sortedBy { it.t }
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        db.getReference("settings/chatOpen").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                chatOpen = snap.getValue(Boolean::class.java) ?: true
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        db.getReference("notices").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                notices = snap.children.mapNotNull { c ->
                    NoticeItem(
                        id = c.key ?: return@mapNotNull null,
                        title = c.child("title").getValue(String::class.java) ?: "",
                        text = c.child("text").getValue(String::class.java) ?: "",
                        t = c.child("t").getValue(Long::class.java) ?: 0L
                    )
                }.sortedByDescending { it.t }
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        db.getReference("meetings").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                meetings = snap.children.mapNotNull { c ->
                    MeetingItem(
                        id = c.key ?: return@mapNotNull null,
                        title = c.child("title").getValue(String::class.java) ?: "",
                        whenTime = c.child("when").getValue(Long::class.java) ?: 0L,
                        place = c.child("place").getValue(String::class.java) ?: ""
                    )
                }.sortedBy { it.whenTime }
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        db.getReference("links").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                links = snap.children.mapNotNull { c ->
                    LinkItem(
                        id = c.key ?: return@mapNotNull null,
                        title = c.child("title").getValue(String::class.java) ?: "",
                        url = c.child("url").getValue(String::class.java) ?: "",
                        uid = c.child("uid").getValue(String::class.java) ?: "",
                        t = c.child("t").getValue(Long::class.java) ?: 0L
                    )
                }.sortedByDescending { it.t }
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        db.getReference("activity").limitToLast(60).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                activity = snap.children.mapNotNull { c ->
                    ActivityItem(
                        id = c.key ?: return@mapNotNull null,
                        text = c.child("text").getValue(String::class.java) ?: "",
                        t = c.child("t").getValue(Long::class.java) ?: 0L
                    )
                }.sortedByDescending { it.t }
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        db.getReference("notifs/$uid").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                notifs = snap.children.mapNotNull { c ->
                    NotifItem(
                        id = c.key ?: return@mapNotNull null,
                        text = c.child("text").getValue(String::class.java) ?: "",
                        t = c.child("t").getValue(Long::class.java) ?: 0L,
                        read = c.child("read").getValue(Boolean::class.java) ?: false
                    )
                }.sortedByDescending { it.t }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    if (currentUser == null || profile == null) {
        LoginScreen(auth = auth, db = db)
        return
    }

    val meUser = profile!!
    val isSup = meUser.role == "sup"
    val unreadNotifs = notifs.count { !it.read }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(AppConfig.APP_NAME, fontWeight = FontWeight.Bold)
                        Text(AppConfig.UNI_NAME, style = MaterialTheme.typography.labelSmall)
                    }
                },
                actions = {
                    BadgedBox(badge = { if (unreadNotifs > 0) Badge { Text("$unreadNotifs") } }) {
                        IconButton(onClick = {
                            notifs.filter { !it.read }.forEach { n ->
                                db.getReference("notifs/${meUser.uid}/${n.id}/read").setValue(true)
                            }
                        }) {
                            Icon(Icons.Default.Notifications, contentDescription = "الإشعارات")
                        }
                    }
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "الوضع"
                        )
                    }
                    IconButton(onClick = { auth.signOut() }) {
                        Icon(Icons.Default.Logout, contentDescription = "خروج")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                val items = listOf("الرئيسية" to Icons.Default.Home, "المهام" to Icons.Default.CheckCircle, "الدردشة" to Icons.Default.Chat, "الفريق" to Icons.Default.Group, "المزيد" to Icons.Default.MoreHoriz)
                items.forEachIndexed { idx, (label, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> HomeTab(meUser, isSup, tasks, notices, meetings, activity, users)
                1 -> TasksTab(meUser, isSup, db, tasks, users)
                2 -> ChatTab(meUser, isSup, chatOpen, db, messages, users)
                3 -> TeamTab(isSup, db, users, tasks)
                else -> MoreTab(meUser, isSup, db, notices, meetings, links, tasks, users)
            }
        }
    }
}

@Composable
private fun LoginScreen(auth: FirebaseAuth, db: FirebaseDatabase) {
    var code by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var setupKey by remember { mutableStateOf("") }
    var setupMode by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(AppConfig.APP_NAME, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
        Text(AppConfig.UNI_NAME, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(20.dp))

        if (setupMode) {
            OutlinedTextField(value = setupKey, onValueChange = { setupKey = it }, label = { Text("مفتاح الإعداد") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
        }
        OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("كود المستخدم") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("كلمة المرور") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        if (error.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(error, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val c = code.trim().lowercase()
                if (c.isEmpty() || password.isEmpty()) {
                    error = "اكتب الكود وكلمة المرور"
                    return@Button
                }
                loading = true
                error = ""
                if (setupMode) {
                    if (setupKey.trim() != AppConfig.SETUP_KEY) {
                        error = "مفتاح الإعداد غير صحيح"
                        loading = false
                        return@Button
                    }
                    auth.createUserWithEmailAndPassword(c + AppConfig.DOMAIN, password)
                        .addOnSuccessListener { res ->
                            val uid = res.user?.uid ?: return@addOnSuccessListener
                            val uMap = mapOf("code" to c, "name" to c, "role" to "sup", "active" to true, "color" to 0, "created" to System.currentTimeMillis())
                            db.getReference("users/$uid").setValue(uMap)
                            db.getReference("setup").setValue(mapOf("done" to true, "t" to System.currentTimeMillis(), "by" to uid))
                            loading = false
                        }
                        .addOnFailureListener { e -> error = e.localizedMessage ?: "خطأ"; loading = false }
                } else {
                    auth.signInWithEmailAndPassword(c + AppConfig.DOMAIN, password)
                        .addOnFailureListener { e -> error = e.localizedMessage ?: "بيانات الدخول غير صحيحة"; loading = false }
                }
            }
        ) {
            Text(if (setupMode) "إنشاء حساب المشرف" else "دخول")
        }
        TextButton(onClick = { setupMode = !setupMode; error = "" }) {
            Text(if (setupMode) "رجوع لتسجيل الدخول" else "إعداد المنصة لأول مرة")
        }
    }
}

@Composable
private fun HomeTab(
    me: UserProfile,
    isSup: Boolean,
    tasks: List<TaskItem>,
    notices: List<NoticeItem>,
    meetings: List<MeetingItem>,
    activity: List<ActivityItem>,
    users: Map<String, UserProfile>
) {
    val total = tasks.size
    val done = tasks.count { it.status == "done" }
    val pct = if (total > 0) (done * 100) / total else 0

    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("مرحباً، ${me.name}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(if (isSup) "مشرف المشروع" else "عضو الفريق", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(10.dp))
                    Text("نسبة الإنجاز: $pct% ($done من $total)", fontWeight = FontWeight.SemiBold)
                    LinearProgressIndicator(progress = { pct / 100f }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
                }
            }
        }
        notices.firstOrNull()?.let { n ->
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("إعلان: ${n.title}", fontWeight = FontWeight.Bold)
                        Text(n.text)
                    }
                }
            }
        }
        meetings.firstOrNull { it.whenTime >= System.currentTimeMillis() - 3600_000L }?.let { m ->
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("الاجتماع القادم: ${m.title}", fontWeight = FontWeight.Bold)
                        if (m.place.isNotBlank()) Text("المكان/الرابط: ${m.place}")
                    }
                }
            }
        }
        item { Text("آخر النشاطات", fontWeight = FontWeight.Bold) }
        items(activity.take(10), key = { it.id }) { act ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(act.text, modifier = Modifier.padding(12.dp))
            }
        }
    }
}

@Composable
private fun TasksTab(
    me: UserProfile,
    isSup: Boolean,
    db: FirebaseDatabase,
    tasks: List<TaskItem>,
    users: Map<String, UserProfile>
) {
    var newTitle by remember { mutableStateOf("") }
    var selectedChapter by remember { mutableStateOf(AppConfig.CHAPTERS.first()) }

    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (isSup) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("إضافة مهمة جديدة", fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("عنوان المهمة") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                val t = newTitle.trim()
                                if (t.isNotEmpty()) {
                                    val ref = db.getReference("tasks").push()
                                    ref.setValue(
                                        mapOf(
                                            "title" to t,
                                            "chapter" to selectedChapter,
                                            "priority" to "md",
                                            "status" to "todo",
                                            "created" to System.currentTimeMillis(),
                                            "by" to me.uid
                                        )
                                    )
                                    db.getReference("activity").push().setValue(
                                        mapOf("uid" to me.uid, "text" to "المشرف أضاف مهمة: $t", "t" to System.currentTimeMillis())
                                    )
                                    newTitle = ""
                                }
                            }
                        ) { Text("إضافة") }
                    }
                }
            }
        }
        items(tasks, key = { it.id }) { task ->
            val canAct = isSup || task.assignees.containsKey(me.uid)
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(task.title, fontWeight = FontWeight.Bold)
                        Text("${task.chapter} · ${AppConfig.STAT_LABELS[task.status] ?: task.status}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (canAct && task.status != "done") {
                        Button(onClick = {
                            db.getReference("tasks/${task.id}").updateChildren(
                                mapOf("status" to "done", "doneAt" to System.currentTimeMillis(), "doneBy" to me.uid)
                            )
                        }) { Text("إنجاز") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatTab(
    me: UserProfile,
    isSup: Boolean,
    chatOpen: Boolean,
    db: FirebaseDatabase,
    messages: List<ChatMessage>,
    users: Map<String, UserProfile>
) {
    var text by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        if (isSup) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (chatOpen) "الدردشة مفتوحة" else "الدردشة موقوفة")
                TextButton(onClick = { db.getReference("settings/chatOpen").setValue(!chatOpen) }) {
                    Text(if (chatOpen) "إيقاف" else "فتح")
                }
            }
        }
        LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages, key = { it.id }) { msg ->
                val sender = users[msg.uid]?.name ?: "عضو"
                val isMine = msg.uid == me.uid
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(10.dp)) {
                        Text(if (isMine) "أنا" else sender, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        Text(msg.text)
                    }
                }
            }
        }
        if (chatOpen || isSup) {
            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = text, onValueChange = { text = it }, modifier = Modifier.weight(1f), placeholder = { Text("اكتب رسالة...") })
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = {
                    val t = text.trim()
                    if (t.isNotEmpty()) {
                        db.getReference("chat").push().setValue(mapOf("uid" to me.uid, "text" to t, "t" to System.currentTimeMillis()))
                        text = ""
                    }
                }) { Icon(Icons.Default.Send, contentDescription = "إرسال") }
            }
        }
    }
}

@Composable
private fun TeamTab(isSup: Boolean, db: FirebaseDatabase, users: Map<String, UserProfile>, tasks: List<TaskItem>) {
    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(users.values.toList(), key = { it.uid }) { u ->
            val userTasks = tasks.filter { it.assignees.containsKey(u.uid) }
            val doneCount = userTasks.count { it.status == "done" }
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("${u.name} ${if (u.role == "sup") "(مشرف)" else ""}", fontWeight = FontWeight.Bold)
                        Text("المهام المنجزة: $doneCount / ${userTasks.size}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (isSup && u.role != "sup") {
                        TextButton(onClick = { db.getReference("users/${u.uid}/active").setValue(!u.active) }) {
                            Text(if (u.active) "تعطيل" else "تفعيل")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreTab(
    me: UserProfile,
    isSup: Boolean,
    db: FirebaseDatabase,
    notices: List<NoticeItem>,
    meetings: List<MeetingItem>,
    links: List<LinkItem>,
    tasks: List<TaskItem>,
    users: Map<String, UserProfile>
) {
    var noticeTitle by remember { mutableStateOf("") }
    var noticeBody by remember { mutableStateOf("") }

    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("حسابي: ${me.name}", fontWeight = FontWeight.Bold)
                    Text("الكود: ${me.code} · الدور: ${if (isSup) "مشرف" else "طالب"}")
                }
            }
        }
        if (isSup) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("نشر إعلان جديد", fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = noticeTitle, onValueChange = { noticeTitle = it }, label = { Text("العنوان") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = noticeBody, onValueChange = { noticeBody = it }, label = { Text("النص") }, modifier = Modifier.fillMaxWidth())
                        Button(onClick = {
                            if (noticeTitle.isNotBlank()) {
                                db.getReference("notices").push().setValue(
                                    mapOf("title" to noticeTitle.trim(), "text" to noticeBody.trim(), "t" to System.currentTimeMillis(), "uid" to me.uid)
                                )
                                noticeTitle = ""
                                noticeBody = ""
                            }
                        }) { Text("نشر") }
                    }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("ملخص التقرير", fontWeight = FontWeight.Bold)
                    Text("إجمالي المهام: ${tasks.size} · المنجزة: ${tasks.count { it.status == "done" }}")
                    Text("الإعلانات: ${notices.size} · الاجتماعات: ${meetings.size} · الروابط: ${links.size}")
                }
            }
        }
    }
}

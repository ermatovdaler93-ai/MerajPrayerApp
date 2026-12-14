package tj.meraj.prayertimes

import android.app.AlarmManager
import android.icu.util.IslamicCalendar
import android.icu.text.SimpleDateFormat as IcuDateFormat
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import android.Manifest
import android.content.pm.PackageManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Date
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

private val DeepGreen = Color(0xFF102B26)
private val CardGreen = Color(0xFF20443A)
private val Gold = Color(0xFFE9D29A)
private val SoftText = Color(0xFFD5E2DC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MerajApp() }
    }
}

@Composable
fun MerajApp() {
    var tab by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = DeepGreen, surface = CardGreen, onPrimary = DeepGreen, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(containerColor = DeepGreen, bottomBar = {
            NavigationBar(containerColor = Color(0xFF0B211D)) {
                listOf("Намоз", "Қуръон", "Зикр", "Қибла", "Танзимот").forEachIndexed { i, label ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Image(painter = painterResource(id = listOf(R.drawable.meraj_app_icon, R.drawable.quran_icon, R.drawable.zikr_icon, R.drawable.qibla_icon, R.drawable.settings_icon)[i]), contentDescription = label, modifier = Modifier.size(26.dp)) }, label = { Text(label) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Gold, selectedTextColor = Gold, indicatorColor = CardGreen, unselectedIconColor = SoftText, unselectedTextColor = SoftText))
                }
            }
        }) { pad ->
            when (tab) {
                0 -> PrayerHome(Modifier.padding(pad))
                1 -> QuranScreen(Modifier.padding(pad))
                2 -> TasbihScreen(Modifier.padding(pad))
                3 -> QiblaScreen(Modifier.padding(pad))
                else -> SettingsScreen(Modifier.padding(pad))
            }
        }
    }
}

@Composable
private fun Page(modifier: Modifier = Modifier, horizontalAlignment: Alignment.Horizontal = Alignment.Start, scrollable: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxSize().background(DeepGreen).padding(16.dp).then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier), horizontalAlignment = horizontalAlignment, content = content)
}
@Composable private fun Heading(s: String) { Text(s, color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold) }

@Composable
private fun PrayerHome(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var showMonth by remember { mutableStateOf(false) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val prayers = remember(now / 60000L) { PrayerTimeCalculator.calculate(Date(now)) }
    LaunchedEffect(Unit) { PrayerAlarmScheduler.scheduleNextDays(context); while (true) { now = System.currentTimeMillis(); delay(1000) } }
    val next = prayers.firstOrNull { it.time.time > now } ?: PrayerTimeCalculator.calculate(Date(now + 86400000L)).first()
    val ms = (next.time.time - now).coerceAtLeast(0)
    val hijriText = remember(now / 60000L) { val h = IslamicCalendar().apply { timeInMillis = now }; IcuDateFormat("d MMMM yyyy", Locale("tg")).apply { calendar = h }.format(Date(now)) }
    val remain = String.format(Locale.getDefault(), "%02d:%02d:%02d", ms / 3600000, (ms / 60000) % 60, (ms / 1000) % 60)
    Page(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painter = painterResource(R.drawable.meraj_app_icon), contentDescription = "Меъроҷ", modifier = Modifier.size(48.dp))
            Spacer(Modifier.width(10.dp))
            Text("МЕЪРОҶ", color = Gold, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        }
        Text("Вақти намоз • Душанбе, Тоҷикистон", color = SoftText)
        Text("Тақвими ҳиҷрӣ: " + hijriText, color = Gold, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))
        Card(colors = CardDefaults.cardColors(containerColor = CardGreen), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("НАМОЗИ НАВБАТӢ", color = Gold, fontWeight = FontWeight.Bold)
                Text(next.titleTg, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text(PrayerTimeCalculator.format(next.time), color = Gold, fontSize = 25.sp)
                Text("То намоз: " + remain, color = SoftText)
            }
        }
        Spacer(Modifier.height(16.dp))
        if (showMonth) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("‹ Имрӯз", color = Gold, modifier = Modifier.clickable { showMonth = false })
                Spacer(Modifier.width(12.dp)); Heading("Тақвими 30-рӯза")
            }
            val days = (0 until 30).map { offset -> Calendar.getInstance().apply { timeInMillis = now; add(Calendar.DAY_OF_YEAR, offset) }.time }
            LazyColumn { items(days) { day ->
                val dayTimes = remember(day) { PrayerTimeCalculator.calculate(day) }
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp).background(CardGreen, RoundedCornerShape(12.dp)).padding(12.dp)) {
                    Text(java.text.SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(day), color = Gold, fontWeight = FontWeight.Bold)
                    Text("Бомдод " + PrayerTimeCalculator.format(dayTimes[0].time) + "   Пешин " + PrayerTimeCalculator.format(dayTimes[1].time) + "   Аср " + PrayerTimeCalculator.format(dayTimes[2].time), color = Color.White, fontSize = 11.sp)
                    Text("Шом " + PrayerTimeCalculator.format(dayTimes[3].time) + "   Хуфтан " + PrayerTimeCalculator.format(dayTimes[4].time), color = SoftText, fontSize = 11.sp)
                }
            } }
        } else {
        Heading("Вақтҳои намоз")
        prayers.forEach { p ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).background(CardGreen, RoundedCornerShape(12.dp)).padding(15.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(p.titleTg, color = Color.White, fontSize = 17.sp)
                Text(PrayerTimeCalculator.format(p.time), color = Gold, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Ҳисоб: Karachi • мазҳаб: Ҳанафӣ • минтақа: Душанбе", color = SoftText, fontSize = 11.sp)
        Text("Вақтҳоро бо тақвими масҷиди маҳаллӣ муқоиса кунед.", color = SoftText, fontSize = 11.sp)
        TextButton(onClick = { showMonth = true }) { Text("Тақвими намозҳо барои 30 рӯз", color = Gold) }
        }
    }
}

@Composable
private fun QuranScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val audioPlayer = remember { QuranAudioPlayer() }
    val quranPrefs = remember { context.getSharedPreferences("meraj_quran_cache", Context.MODE_PRIVATE) }
    var bookmarks by remember { mutableStateOf(quranPrefs.getStringSet("bookmarks", emptySet())?.toSet() ?: emptySet()) }
    DisposableEffect(audioPlayer) { onDispose { audioPlayer.stop() } }
    var audioLoading by remember { mutableStateOf(false) }
    var surahs by remember { mutableStateOf<List<SurahInfo>>(emptyList()) }
    var search by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<SurahInfo?>(null) }
    var verses by remember { mutableStateOf<List<QuranAyah>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { loading = true; try { surahs = QuranRepository.surahs(context) } catch (_: Exception) { error = "Интернетро фаъол кунед." }; loading = false }
    Page(modifier) {
        if (selected == null) {
            Heading("Қуръони карим")
            Text("114 сура • арабӣ • тарҷумаи тоҷикӣ ва русӣ", color = SoftText, fontSize = 12.sp)
            OutlinedTextField(value = search, onValueChange = { search = it }, label = { Text("Ҷустуҷӯи сура") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            if (loading) CircularProgressIndicator(color = Gold)
            error?.let { Text(it, color = Gold) }
            LazyColumn {
                items(surahs.filter { it.englishName.contains(search, true) || it.arabicName.contains(search) || it.number.toString() == search }) { s ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).background(CardGreen, RoundedCornerShape(12.dp)).clickable {
                        selected = s; loading = true; error = null
                        quranPrefs.edit().putInt("last_surah", s.number).apply()
                        scope.launch { try { verses = QuranRepository.verses(context, s.number) } catch (_: Exception) { error = "Сура бор нашуд. Интернетро санҷед." }; loading = false }
                    }.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(s.number.toString(), color = Gold, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) { Text(s.englishName, color = Color.White); Text(s.verses.toString() + " оят", color = SoftText, fontSize = 11.sp) }
                        Text(s.arabicName, color = Gold, fontSize = 19.sp)
                    }
                }
            }
        } else {
            Text("‹ Бозгашт", color = Gold, modifier = Modifier.clickable { selected = null; verses = emptyList() })
            Heading(selected!!.englishName)
            Text("Тарҷума: Абдулмуҳаммад Оятӣ ва Кулиев", color = SoftText, fontSize = 11.sp)
            TextButton(onClick = {
                val key = selected!!.number.toString()
                bookmarks = if (bookmarks.contains(key)) bookmarks - key else bookmarks + key
                quranPrefs.edit().putStringSet("bookmarks", bookmarks).apply()
            }) { Text(if (bookmarks.contains(selected!!.number.toString())) "★ Дар хатчӯбҳо" else "☆ Ба хатчӯбҳо", color = Gold) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = {
                    audioLoading = true
                    scope.launch {
                        try { audioPlayer.play(QuranRepository.audioUrls(context, selected!!.number)) }
                        catch (_: Exception) { error = "Аудио дастрас нашуд. Интернетро санҷед." }
                        audioLoading = false
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = DeepGreen)) {
                    Text(if (audioLoading) "Боргирӣ..." else "▶ Гӯш кардани сура")
                }
                TextButton(onClick = { audioPlayer.stop() }) { Text("Қатъ", color = Gold) }
            }
            if (loading) CircularProgressIndicator(color = Gold)
            error?.let { Text(it, color = Gold) }
            LazyColumn {
                items(verses) { a ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp).background(CardGreen, RoundedCornerShape(12.dp)).padding(13.dp)) {
                        Text(a.arabic, color = Gold, fontSize = 24.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                        Text(a.number.toString() + ". " + a.tajik, color = Color.White, fontSize = 15.sp)
                        Text(a.russian, color = SoftText, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun TasbihScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("meraj_tasbih", Context.MODE_PRIVATE) }
    var count by remember { mutableIntStateOf(prefs.getInt("count", 0)) }
    var phrase by remember { mutableStateOf("Субҳаналлоҳ") }
    Page(modifier, scrollable = true) {
        Heading("Тасбеҳи электронӣ")
        listOf("Субҳаналлоҳ", "Алҳамдулиллоҳ", "Аллоҳу акбар", "Астағфируллоҳ", "Ло илоҳа иллаллоҳ").forEach {
            FilterChip(selected = phrase == it, onClick = { phrase = it }, label = { Text(it) })
        }
        Spacer(Modifier.height(20.dp))
        Card(colors = CardDefaults.cardColors(containerColor = CardGreen), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(phrase, color = Gold, fontSize = 21.sp)
                Text(count.toString(), color = Color.White, fontSize = 64.sp, fontWeight = FontWeight.Bold)
                Button(onClick = { count++; prefs.edit().putInt("count", count).apply() }, modifier = Modifier.fillMaxWidth().height(58.dp), colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = DeepGreen)) { Text("ЗИКР", fontSize = 20.sp) }
                TextButton(onClick = { count = 0; prefs.edit().putInt("count", 0).apply() }) { Text("Аз нав", color = Gold) }
            }
        }
        Spacer(Modifier.height(18.dp))
        Heading("Зикрҳои баъди намоз")
        Text("Субҳаналлоҳ — 33 маротиба", color = Color.White)
        Text("Алҳамдулиллоҳ — 33 маротиба", color = Color.White)
        Text("Аллоҳу акбар — 34 маротиба", color = Color.White)
        Spacer(Modifier.height(12.dp))
        Heading("Зикрҳои саҳару шом")
        Text("Астағфируллоҳ", color = Color.White)
        Text("Субҳаналлоҳи ва биҳамдиҳи", color = Color.White)
        Text("Ло илоҳа иллаллоҳу ваҳдаҳу ло шарика лаҳ", color = Color.White)
    }
}

@Composable
private fun QiblaScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var azimuth by remember { mutableFloatStateOf(Float.NaN) }
    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                val matrix = FloatArray(9); val orientation = FloatArray(3)
                SensorManager.getRotationMatrixFromVector(matrix, e.values); SensorManager.getOrientation(matrix, orientation)
                azimuth = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (sensor != null) sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm.unregisterListener(listener) }
    }
    val direction = if (azimuth.isNaN()) Float.NaN else (243.8f - azimuth + 360f) % 360f
    Page(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Heading("Самти қибла")
        Spacer(Modifier.height(28.dp))
        Text("➤", color = Gold, fontSize = 100.sp, modifier = Modifier.graphicsLayer { rotationZ = if (direction.isNaN()) 0f else direction })
        Text(if (direction.isNaN()) "Сенсори компас дастрас нест" else "Ба тарафи " + direction.roundToInt() + "° гардед", color = Color.White, fontSize = 20.sp, textAlign = TextAlign.Center)
        Text("Самти ҳисобии қибла аз Душанбе: 243.8°", color = SoftText, textAlign = TextAlign.Center)
        Text("Телефонро ҳамвор нигоҳ доред ва аз магнитҳо дур кунед.", color = SoftText, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun SettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("meraj_prayer_settings", Context.MODE_PRIVATE) }
    var adhanEnabled by remember { mutableStateOf(prefs.getBoolean("adhan_enabled", true)) }
    var volume by remember { mutableFloatStateOf(prefs.getFloat("adhan_volume", 1f)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    Page(modifier, scrollable = true) {
        Heading("Танзимот")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(adhanEnabled, { adhanEnabled = it; prefs.edit().putBoolean("adhan_enabled", it).apply() })
            Text("Пахши садои пурраи азон", color = Color.White)
        }
        Text("Баландии садои азон: " + (volume * 100).roundToInt() + "%", color = SoftText)
        Slider(value = volume, onValueChange = { volume = it; prefs.edit().putFloat("adhan_volume", it).apply() }, valueRange = 0f..1f)
        Text("Огоҳӣ дар вақти намоз ва ёдрас 5 дақиқа пеш", color = SoftText)
        listOf("fajr" to "Бомдод", "dhuhr" to "Пешин", "asr" to "Аср", "maghrib" to "Шом", "isha" to "Хуфтан").forEach { pair ->
            var enabled by remember { mutableStateOf(prefs.getBoolean("enabled_" + pair.first, true)) }
            var reminder by remember { mutableStateOf(prefs.getBoolean("reminder_" + pair.first, true)) }
            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp).background(CardGreen, RoundedCornerShape(12.dp)).padding(10.dp)) {
                Text(pair.second, color = Color.White, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(enabled, { enabled = it; prefs.edit().putBoolean("enabled_" + pair.first, it).apply(); PrayerAlarmScheduler.scheduleNextDays(context) })
                    Text("Огоҳӣ дар вақти намоз", color = SoftText, fontSize = 12.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(reminder, { reminder = it; prefs.edit().putBoolean("reminder_" + pair.first, it).apply(); PrayerAlarmScheduler.scheduleNextDays(context) })
                    Text("Ёдрас 5 дақиқа пеш", color = SoftText, fontSize = 12.sp)
                }
            }
        }
        Button(onClick = {
            if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            if (Build.VERSION.SDK_INT >= 31 && !(context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()) {
                context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + context.packageName)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            PrayerAlarmScheduler.scheduleNextDays(context)
        }, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = DeepGreen), modifier = Modifier.fillMaxWidth()) { Text("Фаъол кардани иҷозатҳо") }
        Spacer(Modifier.height(10.dp))
        Heading("Дастури кӯтоҳ")
        Text("Вузӯ: ният, шустани дастҳо, даҳон ва бинӣ, рӯй, дастҳо то оринҷ, масҳи сар ва пойҳо.", color = Color.White)
        Text("Намоз: қиёму қироат, рукуъ, саҷда ва нишаст. Тартиб ва шартҳоро аз омӯзгори боэътимод омӯзед.", color = Color.White)
        Spacer(Modifier.height(8.dp))
        Heading("Дуо")
        Text("رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ", color = Gold, fontSize = 20.sp, textAlign = TextAlign.End)
        Text("Парвардигоро, дар дунё ва охират ба мо некӣ ато кун ва моро аз азоби оташ нигоҳ дор.", color = Color.White)
        Text("Пас аз вузӯ: Ашҳаду алло илоҳа иллаллоҳу ваҳдаҳу ло шарика лаҳ, ва ашҳаду анна Муҳаммадан ъабдуҳу ва расулуҳ.", color = Color.White)
        Text("Вақтҳо бо усули Karachi ва мазҳаби Ҳанафӣ ҳисоб мешаванд. Бо масҷиди маҳаллӣ муқоиса кунед.", color = SoftText, fontSize = 11.sp)
    }
}

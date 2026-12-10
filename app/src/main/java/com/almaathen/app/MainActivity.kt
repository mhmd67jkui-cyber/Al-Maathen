package com.almaathen.app

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.time.temporal.ChronoField
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.Path
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI

private val Night = Color(0xFF090511)
private val Purple = Color(0xFF21102F)
private val PurpleLight = Color(0xFF35164D)
private val Gold = Color(0xFFE9BD61)
private val Cream = Color(0xFFFFF4DE)

private data class City(val name: String, val latitude: Double, val longitude: Double, val timeZone: String = "Africa/Tripoli")
private val cities = listOf(
    City("الأبيار - ليبيا", 32.1900, 20.5960),
    City("بنغازي - ليبيا", 32.1167, 20.0667),
    City("طرابلس - ليبيا", 32.8872, 13.1913),
    City("البيضاء - ليبيا", 32.7627, 21.7551),
    City("درنة - ليبيا", 32.7670, 22.6367),
    City("مصراتة - ليبيا", 32.3754, 15.0925),
    City("سبها - ليبيا", 27.0377, 14.4283),
    City("طبرق - ليبيا", 32.0836, 23.9764),
    City("القاهرة - مصر", 30.0444, 31.2357, "Africa/Cairo"),
    City("الإسكندرية - مصر", 31.2001, 29.9187, "Africa/Cairo"),
    City("تونس - تونس", 36.8065, 10.1815, "Africa/Tunis"),
    City("الجزائر - الجزائر", 36.7538, 3.0588, "Africa/Algiers"),
    City("الدار البيضاء - المغرب", 33.5731, -7.5898, "Africa/Casablanca"),
    City("الرياض - السعودية", 24.7136, 46.6753, "Asia/Riyadh"),
    City("مكة المكرمة - السعودية", 21.3891, 39.8579, "Asia/Riyadh"),
    City("المدينة المنورة - السعودية", 24.5247, 39.5692, "Asia/Riyadh"),
    City("جدة - السعودية", 21.4858, 39.1925, "Asia/Riyadh"),
    City("دبي - الإمارات", 25.2048, 55.2708, "Asia/Dubai"),
    City("أبوظبي - الإمارات", 24.4539, 54.3773, "Asia/Dubai"),
    City("الدوحة - قطر", 25.2854, 51.5310, "Asia/Qatar"),
    City("الكويت - الكويت", 29.3759, 47.9774, "Asia/Kuwait"),
    City("المنامة - البحرين", 26.2235, 50.5876, "Asia/Bahrain"),
    City("عمّان - الأردن", 31.9539, 35.9106, "Asia/Amman"),
    City("بيروت - لبنان", 33.8938, 35.5018, "Asia/Beirut"),
    City("دمشق - سوريا", 33.5138, 36.2765, "Asia/Damascus"),
    City("بغداد - العراق", 33.3152, 44.3661, "Asia/Baghdad"),
    City("إسطنبول - تركيا", 41.0082, 28.9784, "Europe/Istanbul"),
    City("طهران - إيران", 35.6890, 51.3890, "Asia/Tehran"),
    City("كراتشي - باكستان", 24.8607, 67.0011, "Asia/Karachi"),
    City("إسلام آباد - باكستان", 33.6844, 73.0479, "Asia/Karachi"),
    City("نيودلهي - الهند", 28.6139, 77.2090, "Asia/Kolkata"),
    City("دكا - بنغلاديش", 23.8103, 90.4125, "Asia/Dhaka"),
    City("كوالالمبور - ماليزيا", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
    City("جاكرتا - إندونيسيا", -6.2088, 106.8456, "Asia/Jakarta"),
    City("سنغافورة", 1.3521, 103.8198, "Asia/Singapore"),
    City("طوكيو - اليابان", 35.6762, 139.6503, "Asia/Tokyo"),
    City("لندن - بريطانيا", 51.5072, -0.1276, "Europe/London"),
    City("باريس - فرنسا", 48.8566, 2.3522, "Europe/Paris"),
    City("برلين - ألمانيا", 52.5200, 13.4050, "Europe/Berlin"),
    City("روما - إيطاليا", 41.9028, 12.4964, "Europe/Rome"),
    City("مدريد - إسبانيا", 40.4168, -3.7038, "Europe/Madrid"),
    City("موسكو - روسيا", 55.7558, 37.6173, "Europe/Moscow"),
    City("نيويورك - أمريكا", 40.7128, -74.0060, "America/New_York"),
    City("واشنطن - أمريكا", 38.9072, -77.0369, "America/New_York"),
    City("شيكاغو - أمريكا", 41.8781, -87.6298, "America/Chicago"),
    City("لوس أنجلوس - أمريكا", 34.0522, -118.2437, "America/Los_Angeles"),
    City("تورونتو - كندا", 43.6532, -79.3832, "America/Toronto"),
    City("مكسيكو سيتي - المكسيك", 19.4326, -99.1332, "America/Mexico_City"),
    City("ساو باولو - البرازيل", -23.5505, -46.6333, "America/Sao_Paulo"),
    City("بوينس آيرس - الأرجنتين", -34.6037, -58.3816, "America/Argentina/Buenos_Aires"),
    City("كيب تاون - جنوب أفريقيا", -33.9249, 18.4241, "Africa/Johannesburg"),
    City("لاغوس - نيجيريا", 6.5244, 3.3792, "Africa/Lagos"),
    City("نيروبي - كينيا", -1.2921, 36.8219, "Africa/Nairobi"),
    City("سيدني - أستراليا", -33.8688, 151.2093, "Australia/Sydney"),
    City("ملبورن - أستراليا", -37.8136, 144.9631, "Australia/Melbourne"),
    City("أوكلاند - نيوزيلندا", -36.8509, 174.7645, "Pacific/Auckland")
)
private data class PrayerTime(val name: String, val time: String, val millis: Long)
private data class Surah(val number: Int, val name: String, val englishName: String, val ayahs: Int)
private data class Ayah(val number: Int, val text: String, val audio: String?)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createPrayerChannel()
        setContent { AlMaathenApp() }
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val settings = context.getSharedPreferences("almaathen", Context.MODE_PRIVATE)
        if (!settings.getBoolean("notifications_enabled", false)) return
        val prayer = intent.getStringExtra("prayer") ?: "الصلاة"
        val cityName = intent.getStringExtra("city_name") ?: return
        if (settings.getString("city_name", null) != cityName) return
        val city = cities.firstOrNull { it.name == cityName } ?: return
        val nextDate = LocalDate.now(ZoneId.of(city.timeZone)).plusDays(1)
        schedulePrayerNotificationsForDate(context, city, nextDate, onlyFuture = false)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel("prayer_times", "تنبيهات الصلاة", NotificationManager.IMPORTANCE_HIGH))
        }
        val notification = NotificationCompat.Builder(context, "prayer_times")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("حان وقت $prayer")
            .setContentText("حيّ على الصلاة")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        manager.notify(prayer.hashCode(), notification)
    }
}

private fun Context.createPrayerChannel() {
    if (Build.VERSION.SDK_INT >= 26) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(NotificationChannel("prayer_times", "تنبيهات الصلاة", NotificationManager.IMPORTANCE_HIGH))
    }
}

private fun prayerRequestCode(prayer: PrayerTime, city: City): Int {
    val day = java.time.Instant.ofEpochMilli(prayer.millis).atZone(ZoneId.of(city.timeZone)).toLocalDate()
    return "${city.name}_${prayer.name}_$day".hashCode()
}

private fun schedulePrayerNotification(context: Context, prayer: PrayerTime, city: City) {
    val intent = Intent(context, PrayerAlarmReceiver::class.java)
        .putExtra("prayer", prayer.name)
        .putExtra("city_name", city.name)
    val pending = PendingIntent.getBroadcast(
        context, prayerRequestCode(prayer, city), intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, prayer.millis, pending)
}

private fun schedulePrayerNotificationsForDate(context: Context, city: City, date: LocalDate, onlyFuture: Boolean) {
    val now = System.currentTimeMillis()
    calculatePrayerTimesOffline(city, date)
        .filter { !onlyFuture || it.millis > now }
        .forEach { schedulePrayerNotification(context, it, city) }
}

private fun cancelPrayerNotifications(context: Context, city: City) {
    val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val zone = ZoneId.of(city.timeZone)
    val today = LocalDate.now(zone)
    val names = listOf("الفجر", "الظهر", "العصر", "المغرب", "العشاء")
    for (offset in -1L..7L) {
        val date = today.plusDays(offset)
        for (name in names) {
            val sample = PrayerTime(name, "", date.atStartOfDay(zone).toInstant().toEpochMilli())
            val intent = Intent(context, PrayerAlarmReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context, prayerRequestCode(sample, city), intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pending != null) {
                alarm.cancel(pending)
                pending.cancel()
            }
        }
    }
}

class PrayerBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val settings = context.getSharedPreferences("almaathen", Context.MODE_PRIVATE)
        if (!settings.getBoolean("notifications_enabled", false)) return
        val cityName = settings.getString("city_name", null)
        val city = cities.firstOrNull { it.name == cityName } ?: cities.first()
        val today = LocalDate.now(ZoneId.of(city.timeZone))
        schedulePrayerNotificationsForDate(context, city, today, onlyFuture = true)
        schedulePrayerNotificationsForDate(context, city, today.plusDays(1), onlyFuture = false)
    }
}

private fun calculatePrayerTimesOffline(city: City, date: LocalDate = LocalDate.now(ZoneId.of(city.timeZone))): List<PrayerTime> {
    // Local Egyptian-style calculation (Fajr 19.5°, Isha 17.5°, Asr shadow factor 1).
    // No network request is made; local time zone and daylight-saving rules come from the selected city.
    val jd = date.toEpochDay().toDouble() + 2440588.0
    val n = jd - 2451545.0
    fun radians(deg: Double) = deg * PI / 180.0
    fun degrees(rad: Double) = rad * 180.0 / PI
    fun norm360(value: Double): Double = ((value % 360.0) + 360.0) % 360.0
    val meanLongitude = norm360(280.46 + 0.9856474 * n)
    val meanAnomaly = radians(norm360(357.528 + 0.9856003 * n))
    val eclipticLongitude = radians(norm360(meanLongitude + 1.915 * sin(meanAnomaly) + 0.020 * sin(2.0 * meanAnomaly)))
    val obliquity = radians(23.439 - 0.0000004 * n)
    val declination = kotlin.math.asin(sin(obliquity) * sin(eclipticLongitude))
    val rightAscension = norm360(degrees(atan2(cos(obliquity) * sin(eclipticLongitude), cos(eclipticLongitude))))
    var equationOfTime = meanLongitude - rightAscension
    if (equationOfTime > 180.0) equationOfTime -= 360.0
    if (equationOfTime < -180.0) equationOfTime += 360.0
    val latitude = radians(city.latitude)
    val longitude = city.longitude
    val zoneId = ZoneId.of(city.timeZone)
    val timezone = date.atTime(12, 0).atZone(zoneId).offset.totalSeconds / 3600.0
    val solarNoon = 12.0 + timezone - longitude / 15.0 - equationOfTime / 60.0

    fun hourAngle(altitudeDegrees: Double): Double {
        val altitude = radians(altitudeDegrees)
        val numerator = sin(altitude) - sin(latitude) * sin(declination)
        val denominator = cos(latitude) * cos(declination)
        val cosine = (numerator / denominator).coerceIn(-1.0, 1.0)
        return degrees(kotlin.math.acos(cosine))
    }
    val sunriseAngle = hourAngle(-0.833)
    val fajrAngle = hourAngle(-19.5)
    val ishaAngle = hourAngle(-17.5)
    val asrAltitude = degrees(kotlin.math.atan(1.0 / (1.0 + kotlin.math.tan(kotlin.math.abs(latitude - declination)))))
    val asrAngle = hourAngle(asrAltitude)
    fun localTime(hours: Double): Pair<String, Long> {
        var totalMinutes = kotlin.math.round(hours * 60.0).toInt()
        totalMinutes = ((totalMinutes % 1440) + 1440) % 1440
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        val instant = date.atStartOfDay(zoneId).plusMinutes(totalMinutes.toLong()).toInstant()
        return String.format(Locale.US, "%02d:%02d", h, m) to instant.toEpochMilli()
    }
    val values = listOf(
        "الفجر" to (solarNoon - fajrAngle * 4.0 / 60.0),
        "الظهر" to (solarNoon + 2.0 / 60.0),
        "العصر" to (solarNoon + asrAngle * 4.0 / 60.0),
        "المغرب" to (solarNoon + sunriseAngle * 4.0 / 60.0),
        "العشاء" to (solarNoon + ishaAngle * 4.0 / 60.0)
    )
    return values.map { (name, hours) ->
        val (formatted, millis) = localTime(hours)
        PrayerTime(name, formatted, millis)
    }
}

private val arabicSurahNames = listOf(
    "الفاتحة", "البقرة", "آل عمران", "النساء", "المائدة", "الأنعام", "الأعراف", "الأنفال", "التوبة", "يونس",
    "هود", "يوسف", "الرعد", "إبراهيم", "الحجر", "النحل", "الإسراء", "الكهف", "مريم", "طه",
    "الأنبياء", "الحج", "المؤمنون", "النور", "الفرقان", "الشعراء", "النمل", "القصص", "العنكبوت", "الروم",
    "لقمان", "السجدة", "الأحزاب", "سبأ", "فاطر", "يس", "الصافات", "ص", "الزمر", "غافر",
    "فصلت", "الشورى", "الزخرف", "الدخان", "الجاثية", "الأحقاف", "محمد", "الفتح", "الحجرات", "ق",
    "الذاريات", "الطور", "النجم", "القمر", "الرحمن", "الواقعة", "الحديد", "المجادلة", "الحشر", "الممتحنة",
    "الصف", "الجمعة", "المنافقون", "التغابن", "الطلاق", "التحريم", "الملك", "القلم", "الحاقة", "المعارج",
    "نوح", "الجن", "المزمل", "المدثر", "القيامة", "الإنسان", "المرسلات", "النبأ", "النازعات", "عبس",
    "التكوير", "الانفطار", "المطففين", "الانشقاق", "البروج", "الطارق", "الأعلى", "الغاشية", "الفجر", "البلد",
    "الشمس", "الليل", "الضحى", "الشرح", "التين", "العلق", "القدر", "البينة", "الزلزلة", "العاديات",
    "القارعة", "التكاثر", "العصر", "الهمزة", "الفيل", "قريش", "الماعون", "الكوثر", "الكافرون", "النصر",
    "المسد", "الإخلاص", "الفلق", "الناس"
)

private suspend fun fetchSurahs(context: Context): List<Surah> = withContext(Dispatchers.IO) {
    val verseCounts = mutableMapOf<Int, Int>()
    context.assets.open("quran-uthmani.txt").bufferedReader(Charsets.UTF_8).useLines { rows ->
        rows.forEach { line ->
            val fields = line.split('|', limit = 3)
            if (fields.size == 3) {
                val surahNumber = fields[0].toIntOrNull()
                val ayahNumber = fields[1].toIntOrNull()
                if (surahNumber != null && ayahNumber != null && surahNumber in 1..114 && ayahNumber > 0) {
                    verseCounts[surahNumber] = maxOf(verseCounts[surahNumber] ?: 0, ayahNumber)
                }
            }
        }
    }
    val totalAyahs = verseCounts.values.sum()
    check(verseCounts.size == 114 && totalAyahs == 6236 && arabicSurahNames.size == 114) {
        "Bundled Quran data validation failed"
    }
    (1..114).map { number ->
        Surah(number, arabicSurahNames[number - 1], "", verseCounts[number] ?: error("Missing surah $number"))
    }
}

private suspend fun fetchAyahs(context: Context, number: Int): List<Ayah> = withContext(Dispatchers.IO) {
    require(number in 1..114) { "Invalid surah number" }
    val result = context.assets.open("quran-uthmani.txt").bufferedReader(Charsets.UTF_8).useLines { rows ->
        rows.mapNotNull { line ->
            val fields = line.split('|', limit = 3)
            if (fields.size == 3 && fields[0].toIntOrNull() == number) {
                val ayahNumber = fields[1].toIntOrNull()
                if (ayahNumber != null && ayahNumber > 0) Ayah(ayahNumber, fields[2], null) else null
            } else null
        }.toList()
    }
    check(result.isNotEmpty()) { "Surah text missing from bundled Quran data" }
    result
}

private fun qiblaBearing(latitude: Double, longitude: Double): Float {
    val kaabaLat = 21.4225 * PI / 180.0
    val kaabaLon = 39.8262 * PI / 180.0
    val lat = latitude * PI / 180.0
    val lon = longitude * PI / 180.0
    val dLon = kaabaLon - lon
    val y = sin(dLon)
    val x = cos(lat) * kotlin.math.tan(kaabaLat) - sin(lat) * cos(dLon)
    return ((atan2(y, x) * 180.0 / PI + 360.0) % 360.0).toFloat()
}

@Composable
private fun AlMaathenApp() {
    var showWelcome by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(1800); showWelcome = false }
    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, secondary = Color(0xFFB78BE0), background = Night, surface = Purple, onPrimary = Night, onBackground = Cream, onSurface = Cream)) {
        if (showWelcome) WelcomeScreen() else MainHome()
    }
}

@Composable
private fun WelcomeScreen() {
    val transition = rememberInfiniteTransition(label = "welcome-glow")
    val shimmer by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Reverse),
        label = "welcome-shimmer"
    )
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                listOf(Color(0xFF101126), Color(0xFF332344), Color(0xFF9A665C), Color(0xFFE2B77D))
            )
        )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (i in 0 until 34) {
                val x = ((i * 73) % 997) / 997f * w
                val y = ((i * 137) % 701) / 1000f * h
                drawCircle(Color(0xFFFFE9BE).copy(alpha = if (i % 4 == 0) shimmer else 0.34f), radius = if (i % 4 == 0) 2.1.dp.toPx() else 1.1.dp.toPx(), center = androidx.compose.ui.geometry.Offset(x, y))
            }
            drawCircle(Color(0xFFFFD89A).copy(alpha = 0.16f), radius = w * 0.48f, center = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.73f))
            drawCircle(Color(0xFFFFD89A).copy(alpha = 0.9f), radius = w * 0.105f, center = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.70f))
            drawRect(Color(0xFF171126).copy(alpha = 0.88f), topLeft = androidx.compose.ui.geometry.Offset(0f, h * 0.86f), size = androidx.compose.ui.geometry.Size(w, h * 0.14f))
        }
        Column(
            Modifier.fillMaxSize().padding(horizontal = 30.dp, vertical = 42.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("☾", color = Color(0xFFFFE2A3), fontSize = 54.sp)
            Text("المآذن", color = Color(0xFFFFE2A3), fontSize = 43.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(7.dp))
            Text("رفيقك إلى الصلاة والذكر والقرآن", color = Color(0xFFFFF1DE), fontSize = 13.sp)
            Spacer(Modifier.height(38.dp))
            Text("أهلاً بك في المآذن", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(13.dp))
            Text(
                "نسأل الله أن يجعل هذا العمل خالصاً لوجهه الكريم، ونافعاً لكل من يستخدمه",
                color = Color(0xFFFFF1E2), fontSize = 14.sp, textAlign = TextAlign.Center, lineHeight = 25.sp
            )
            Spacer(Modifier.height(28.dp))
            HorizontalDivider(Modifier.width(92.dp), color = Color(0xFFFFE2A3).copy(alpha = 0.75f))
            Spacer(Modifier.height(22.dp))
            Text(
                "﴿ إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَوْقُوتًا ﴾",
                color = Color(0xFFFFE2A3), fontSize = 16.sp, textAlign = TextAlign.Center, lineHeight = 31.sp
            )
            Text("سورة النساء • الآية 103", color = Color(0xFFFFEED8), fontSize = 12.sp)
            Spacer(Modifier.height(34.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = Color(0xFFFFE2A3),
                trackColor = Color.White.copy(alpha = 0.18f),
                strokeWidth = 3.dp
            )
            Spacer(Modifier.height(16.dp))
            Text("محمد البدري", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
@Composable
private fun MainHome() {
    var selected by remember { mutableStateOf("الرئيسية") }
    val nav = listOf("الرئيسية", "القرآن", "الأذكار", "القبلة", "التقويم")
    Scaffold(containerColor = Night, bottomBar = {
        NavigationBar(containerColor = Color(0xFF130B20), contentColor = Gold) {
            nav.forEach { item ->
                NavigationBarItem(selected = selected == item, onClick = { selected = item }, label = { Text(item, fontSize = 10.sp) },
                    icon = { Icon(when(item) { "الرئيسية" -> Icons.Default.Home; "القرآن" -> Icons.Default.MenuBook; "الأذكار" -> Icons.Default.Star; "القبلة" -> Icons.Default.Explore; else -> Icons.Default.CalendarMonth }, contentDescription = item) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = Gold, selectedTextColor = Gold, indicatorColor = PurpleLight, unselectedIconColor = Color.LightGray, unselectedTextColor = Color.LightGray))
            }
        }
    }) { padding ->
        when(selected) {
            "الرئيسية" -> PrayerHome(padding, onNavigate = { selected = it })
            "القرآن" -> QuranScreen(padding)
            "الأذكار" -> AdhkarScreen(padding)
            "القبلة" -> QiblaScreen(padding)
            else -> HijriCalendarScreen(padding)
        }
    }
}

@Composable
private fun FlagMapMark() {
    Canvas(Modifier.size(82.dp,62.dp)) {
        val map=Path().apply {
            moveTo(size.width*.08f,size.height*.28f); lineTo(size.width*.20f,size.height*.16f)
            lineTo(size.width*.36f,size.height*.18f); lineTo(size.width*.48f,size.height*.07f)
            lineTo(size.width*.61f,size.height*.13f); lineTo(size.width*.72f,size.height*.10f)
            lineTo(size.width*.82f,size.height*.27f); lineTo(size.width*.94f,size.height*.34f)
            lineTo(size.width*.87f,size.height*.50f); lineTo(size.width*.91f,size.height*.67f)
            lineTo(size.width*.76f,size.height*.78f); lineTo(size.width*.68f,size.height*.92f)
            lineTo(size.width*.52f,size.height*.84f); lineTo(size.width*.39f,size.height*.90f)
            lineTo(size.width*.29f,size.height*.76f); lineTo(size.width*.16f,size.height*.72f)
            lineTo(size.width*.11f,size.height*.54f); close()
        }
        clipPath(map) {
            drawRect(Color(0xFFE33D45),size=androidx.compose.ui.geometry.Size(size.width,size.height/3))
            drawRect(Color(0xFF080808),topLeft=androidx.compose.ui.geometry.Offset(0f,size.height/3),size=androidx.compose.ui.geometry.Size(size.width,size.height/3))
            drawRect(Color(0xFF168447),topLeft=androidx.compose.ui.geometry.Offset(0f,size.height*2/3),size=androidx.compose.ui.geometry.Size(size.width,size.height/3))
            drawCircle(Color.White,radius=size.height*.085f,center=androidx.compose.ui.geometry.Offset(size.width*.52f,size.height*.5f))
            drawCircle(Color(0xFF080808),radius=size.height*.075f,center=androidx.compose.ui.geometry.Offset(size.width*.545f,size.height*.48f))
            drawCircle(Color.White,radius=size.height*.025f,center=androidx.compose.ui.geometry.Offset(size.width*.59f,size.height*.5f))
        }
        drawPath(map,Gold,style=Stroke(width=1.4.dp.toPx()))
    }
}

@Composable
private fun PrayerHome(padding: PaddingValues, onNavigate: (String) -> Unit) {
    val context = LocalContext.current
    val localSettings = remember { context.getSharedPreferences("almaathen", Context.MODE_PRIVATE) }
    var city by remember {
        mutableStateOf<City?>(cities.firstOrNull { it.name == localSettings.getString("city_name", null) } ?: cities.first())
    }
    var cityMenu by remember { mutableStateOf(false) }
    var prayers by remember { mutableStateOf<List<PrayerTime>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var showPrevious by remember { mutableStateOf(false) }
    var notifications by remember {
        mutableStateOf(localSettings.getBoolean("notifications_enabled", NotificationManagerCompat.from(context).areNotificationsEnabled()) && NotificationManagerCompat.from(context).areNotificationsEnabled())
    }
    var iqamaOffset by remember { mutableIntStateOf(context.getSharedPreferences("almaathen", Context.MODE_PRIVATE).getInt("iqama_offset", 15)) }
    var showIqamaSettings by remember { mutableStateOf(false) }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notifications = granted && NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (!notifications) error = "لم يُسمح بالإشعارات. يمكنك تفعيلها من إعدادات التطبيق في الهاتف."
    }
    LaunchedEffect(notifications, city) {
        localSettings.edit().putBoolean("notifications_enabled", notifications).apply()
        val selectedCity = city ?: return@LaunchedEffect
        val previousCityName = localSettings.getString("scheduled_city_name", null)
        if (previousCityName != null && previousCityName != selectedCity.name) {
            cities.firstOrNull { it.name == previousCityName }?.let { cancelPrayerNotifications(context, it) }
        }
        val today = LocalDate.now(ZoneId.of(selectedCity.timeZone))
        if (notifications && NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            schedulePrayerNotificationsForDate(context, selectedCity, today, onlyFuture = true)
            schedulePrayerNotificationsForDate(context, selectedCity, today.plusDays(1), onlyFuture = false)
            localSettings.edit().putString("scheduled_city_name", selectedCity.name).apply()
        } else {
            cancelPrayerNotifications(context, selectedCity)
            localSettings.edit().remove("scheduled_city_name").apply()
        }
    }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while(true) { now = System.currentTimeMillis(); delay(1000) } }
    LaunchedEffect(city) {
        val selectedCity = city ?: return@LaunchedEffect
        localSettings.edit().putString("city_name", selectedCity.name).apply()
        loading = true; error = null
        prayers = calculatePrayerTimesOffline(selectedCity)
        loading = false
    }
    val next = prayers.firstOrNull { it.millis > now } ?: prayers.firstOrNull()?.let { it.copy(millis = it.millis + 24L * 60L * 60L * 1000L) }
    val previous = prayers.lastOrNull { it.millis <= now } ?: prayers.lastOrNull()?.let { it.copy(millis = it.millis - 24L * 60L * 60L * 1000L) }
    val target = if(showPrevious) previous else next
    val delta = target?.let { kotlin.math.abs(it.millis - now) / 1000L } ?: 0L
    val duration = "%02d:%02d:%02d".format(delta/3600, (delta%3600)/60, delta%60)
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text("السلام عليكم", color = Color(0xFFD7C2E8), fontSize = 12.sp)
                        Text("المآذن", color = Gold, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                        Text("رفيقك إلى الطمأنينة", color = Color(0xFFD7C2E8), fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        FlagMapMark()
                        Text("ليبيا", color = Color(0xFFD7C2E8), fontSize = 10.sp)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        OutlinedButton(onClick = { cityMenu = true }, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, Gold.copy(alpha = 0.6f))) {
                            Text(city?.name ?: "اختر المدينة", color = Gold)
                        }
                        DropdownMenu(expanded = cityMenu, onDismissRequest = { cityMenu = false }) {
                            cities.forEach { c -> DropdownMenuItem(text = { Text(c.name) }, onClick = { city = c; cityMenu = false }) }
                        }
                    }
                    TextButton(onClick = {
                        val allowed = NotificationManagerCompat.from(context).areNotificationsEnabled()
                        if (notifications) {
                            notifications = false
                        } else if (Build.VERSION.SDK_INT >= 33 &&
                            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                            notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                        } else if (allowed) {
                            notifications = true
                            error = null
                        } else {
                            notifications = false
                            error = "الإشعارات محظورة من إعدادات الهاتف. فعّل إشعارات تطبيق المآذن ثم حاول مجدداً."
                        }
                    }) {
                        Icon(if (notifications) Icons.Default.NotificationsActive else Icons.Default.Notifications, null, tint = Gold)
                        Text(if (notifications) "التنبيهات مفعلة" else "تفعيل التنبيهات", color = Gold, fontSize = 11.sp)
                    }
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = Purple), border = BorderStroke(1.dp, Gold)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if(showPrevious) "الصلاة السابقة" else "الصلاة القادمة", color = Cream, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(target?.name ?: "اختر مدينتك أولاً", color = Gold, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text(if(target == null) "لا نعرض مواقيت تخمينية" else if(showPrevious) "منذ دخول الوقت: $duration" else "الوقت المتبقي: $duration", color = Color(0xFFD6C5E3), fontSize = 13.sp)
                    TextButton(onClick = { showPrevious = !showPrevious }) { Text(if(showPrevious) "عرض الصلاة القادمة" else "عرض الصلاة السابقة", color = Gold) }
                    HorizontalDivider(color = Color(0xFF76558B))
                    if(loading) CircularProgressIndicator(color = Gold)
                    prayers.forEach { p ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(p.time, color = Gold, fontWeight = FontWeight.SemiBold)
                            Text(p.name, color = Cream)
                        }
                    }
                    if(error != null) Text(error!!, color = Color(0xFFFFB4AB), fontSize = 12.sp)
                    if(city != null && prayers.isEmpty() && !loading) Text("لا توجد بيانات مواقيت متاحة حالياً.", color = Cream)
                    if(notifications && next != null) {
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = {
                            val allowed = NotificationManagerCompat.from(context).areNotificationsEnabled()
                            if (!allowed) {
                                notifications = false
                                if (Build.VERSION.SDK_INT >= 33 &&
                                    context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                    notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    error = "فعّل إشعارات تطبيق المآذن من إعدادات الهاتف أولاً."
                                }
                            } else {
                                try {
                                    if (city == null) {
                                        error = "اختر المدينة أولاً."
                                    } else {
                                        val selectedCity = city!!
                                        val today = LocalDate.now(ZoneId.of(selectedCity.timeZone))
                                        schedulePrayerNotificationsForDate(context, selectedCity, today, onlyFuture = true)
                                        schedulePrayerNotificationsForDate(context, selectedCity, today.plusDays(1), onlyFuture = false)
                                        error = "تمت جدولة تنبيهات الصلوات المتبقية واليوم التالي."
                                    }
                                } catch (_: Exception) {
                                    error = "تعذر جدولة التنبيه على هذا الجهاز."
                                }
                            }
                        }, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Night)) { Text("إعادة جدولة تنبيهات الصلوات") }
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HomeFeatureTile("القرآن الكريم", "قراءة المصحف دون صوت", Icons.Default.MenuBook, Modifier.weight(1f)) { onNavigate("القرآن") }
                HomeFeatureTile("الأذكار", "لا يوجد عدّاد إلكتروني", Icons.Default.Star, Modifier.weight(1f)) { onNavigate("الأذكار") }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HomeFeatureTile("التقويم الهجري", "المناسبات الإسلامية", Icons.Default.CalendarMonth, Modifier.weight(1f)) { onNavigate("التقويم") }
                HomeFeatureTile("القبلة", "اتجاه الكعبة", Icons.Default.Explore, Modifier.weight(1f)) { onNavigate("القبلة") }
            }
        }
        item {
            Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Purple),border=BorderStroke(1.dp,Gold.copy(alpha=.5f))) {
                Column(Modifier.padding(16.dp)) {
                    Text("موعد الإقامة",color=Gold,fontSize=19.sp,fontWeight=FontWeight.Bold)
                    Text("الإقامة بعد الأذان بـ $iqamaOffset دقيقة",color=Cream,fontSize=17.sp)
                    Text("اضبط المدة وفق مسجدك؛ وقت الإقامة يختلف من مسجد لآخر.",color=Color(0xFFD7C2E8),fontSize=12.sp)
                    TextButton(onClick={showIqamaSettings=true}) { Text("تعديل مدة الإقامة",color=Gold) }
                }
            }
        }
        item { FeaturePanel("تنبيهات الصلاة", "يمكن جدولة تنبيه الصلاة القادمة بعد اختيار المدينة. يتطلب ظهور التنبيه السماح بإشعارات التطبيق.") }
        item { Text("تُحسب المواقيت محلياً على طريقة الحساب المصرية (فجر 19.5° وعشاء 17.5°)، وقد تختلف دقائق عن تقويم مسجدك.", color = Color(0xFFBDAACD), fontSize = 11.sp, textAlign = TextAlign.Center) }
    }
    if(showIqamaSettings) AlertDialog(onDismissRequest={showIqamaSettings=false},containerColor=Purple,
        title={Text("مدة الإقامة بعد الأذان",color=Gold)},
        text={Column {
            Text("$iqamaOffset دقيقة",color=Cream,fontSize=22.sp,fontWeight=FontWeight.Bold)
            Slider(value=iqamaOffset.toFloat(),onValueChange={iqamaOffset=it.toInt()},valueRange=0f..60f,steps=11)
            Text("هذا إعداد عام للتطبيق وليس موعداً رسمياً من المسجد.",color=Color(0xFFD7C2E8),fontSize=12.sp)
        }},
        confirmButton={TextButton(onClick={context.getSharedPreferences("almaathen",Context.MODE_PRIVATE).edit().putInt("iqama_offset",iqamaOffset).apply();showIqamaSettings=false}) { Text("حفظ",color=Gold) }},
        dismissButton={TextButton(onClick={showIqamaSettings=false}) { Text("إلغاء",color=Cream) }})
}

@Composable
private fun QuranScreen(padding: PaddingValues) {
    val context = LocalContext.current
    var surahs by remember { mutableStateOf<List<Surah>>(emptyList()) }
    var selected by remember { mutableStateOf<Surah?>(null) }
    var ayahs by remember { mutableStateOf<List<Ayah>>(emptyList()) }
    var loadingSurahs by remember { mutableStateOf(true) }
    var loadingAyahs by remember { mutableStateOf(false) }
    var surahRetry by remember { mutableIntStateOf(0) }
    var ayahRetry by remember { mutableIntStateOf(0) }
    var surahError by remember { mutableStateOf<String?>(null) }
    var ayahError by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var fontSize by remember { mutableIntStateOf(24) }

    LaunchedEffect(surahRetry) {
        loadingSurahs = true
        surahError = null
        try {
            surahs = fetchSurahs(context)
        } catch (_: Exception) {
            surahError = "تعذر قراءة فهرس القرآن المضمّن في التطبيق. أعد تثبيت النسخة أو حدّثها."
        } finally {
            loadingSurahs = false
        }
    }

    LaunchedEffect(selected?.number, ayahRetry) {
        val current = selected ?: return@LaunchedEffect
        ayahs = emptyList()
        ayahError = null
        loadingAyahs = true
        runCatching { fetchAyahs(context, current.number) }
            .onSuccess {
                ayahs = it
                context.getSharedPreferences("almaathen_quran", Context.MODE_PRIVATE)
                    .edit().putInt("last_surah", current.number).apply()
            }
            .onFailure { ayahError = "تعذر قراءة السورة من ملف القرآن المضمّن. أعد تثبيت النسخة أو حدّثها." }
        loadingAyahs = false
    }

    if (selected == null) {
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp)) {
            item {
                Text("القرآن الكريم", color = Gold, fontSize = 28.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().padding(top=10.dp), textAlign = TextAlign.Center)
                Text("المصحف كاملاً محفوظ داخل التطبيق • قراءة دون إنترنت",
                    color=Color(0xFFD7C2E8),fontSize=12.sp,
                    modifier=Modifier.fillMaxWidth().padding(bottom=4.dp),textAlign=TextAlign.Center)
                Text("نص القرآن: مشروع تنزيل (Tanzil) • tanzil.net",
                    color=Color(0xFFBDAACD),fontSize=10.sp,
                    modifier=Modifier.fillMaxWidth().padding(bottom=10.dp),textAlign=TextAlign.Center)
                OutlinedTextField(value=searchQuery,onValueChange={searchQuery=it},modifier=Modifier.fillMaxWidth(),
                    singleLine=true,placeholder={Text("ابحث عن سورة بالاسم أو الرقم")},shape=RoundedCornerShape(18.dp),
                    colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Gold,unfocusedBorderColor=PurpleLight,cursorColor=Gold))
            }
            if (loadingSurahs) item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Gold)
                }
            }
            if (surahError != null) item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(surahError!!, color = Color(0xFFFFB4AB), textAlign = TextAlign.Center)
                    TextButton(onClick = { surahError = null; surahRetry++ }) { Text("إعادة المحاولة", color = Gold) }
                }
            }
            items(surahs.filter { it.name.contains(searchQuery.trim(),ignoreCase=true) || it.number.toString().contains(searchQuery.trim()) }, key = { it.number }) { s ->
                Card(onClick = {
                    selected = s
                    ayahs = emptyList()
                    ayahError = null
                }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Purple)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${s.ayahs} آية", color = Color(0xFFD5C2E5))
                        Text(s.name, color = Cream, fontWeight = FontWeight.Bold)
                        Text("${s.number}", color = Gold)
                    }
                }
            }
        }
    } else {
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp)) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { selected = null; ayahs = emptyList() }) { Text("السور", color = Gold) }
                    Text(selected!!.name, color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                Text("رواية حفص • نص عثماني • قراءة فقط", color = Color(0xFFD7C2E8),
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { fontSize = (fontSize - 2).coerceAtLeast(18) }) { Text("تصغير الخط", color = Cream) }
                    Text("${fontSize}sp", color = Gold)
                    TextButton(onClick = { fontSize = (fontSize + 2).coerceAtMost(36) }) { Text("تكبير الخط", color = Cream) }
                }
                if (loadingAyahs) Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Gold)
                }
                if (ayahError != null) Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(ayahError!!, color = Color(0xFFFFB4AB), textAlign = TextAlign.Center)
                    TextButton(onClick = { ayahs = emptyList(); ayahError = null; ayahRetry++ }) {
                        Text("إعادة المحاولة", color = Gold)
                    }
                }
            }
            if (selected!!.number != 1 && selected!!.number != 9) {
                item {
                    Text("بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
                        color = Gold, fontSize = fontSize.sp, lineHeight = (fontSize * 1.8).sp,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp))
                }
            }
            items(ayahs, key = { it.number }) { ayah ->
                Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                    val displayedText = if (selected!!.number != 1 && selected!!.number != 9 && ayah.number == 1)
                        ayah.text.removePrefix("بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ").trimStart()
                    else ayah.text
                    Text(displayedText, color = Cream, fontSize = fontSize.sp, lineHeight = (fontSize * 1.8).sp,
                        textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                    Text("﴿ ${ayah.number} ﴾", color = Gold, fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    HorizontalDivider(color = PurpleLight)
                }
            }
        }
    }
}

@Composable
private fun AdhkarScreen(padding: PaddingValues) {
    val sections=listOf(
        "أذكار الصباح" to listOf("أصبحنا وأصبح الملك لله، والحمد لله، لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير.","اللهم بك أصبحنا وبك أمسينا وبك نحيا وبك نموت وإليك النشور.","رضيت بالله رباً، وبالإسلام ديناً، وبمحمد ﷺ نبياً.","اللهم إني أسألك العفو والعافية في الدنيا والآخرة.","سبحان الله وبحمده."),
        "أذكار المساء" to listOf("أمسينا وأمسى الملك لله، والحمد لله، لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير.","اللهم بك أمسينا وبك أصبحنا وبك نحيا وبك نموت وإليك المصير.","رضيت بالله رباً، وبالإسلام ديناً، وبمحمد ﷺ نبياً.","اللهم إني أسألك العفو والعافية في الدنيا والآخرة.","أستغفر الله وأتوب إليه."),
        "أذكار بعد الصلاة" to listOf("أستغفر الله، أستغفر الله، أستغفر الله.","اللهم أنت السلام ومنك السلام، تباركت يا ذا الجلال والإكرام.","سبحان الله، والحمد لله، والله أكبر."),
        "أذكار متنوعة" to listOf("لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير.","سبحان الله وبحمده، سبحان الله العظيم.","اللهم صل وسلم على نبينا محمد.")
    )
    var expanded by remember { mutableStateOf("أذكار الصباح") }
    LazyColumn(Modifier.fillMaxSize().padding(padding),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        item {
            Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.fillMaxWidth()) {
                Text("الأذكار",color=Gold,fontSize=28.sp,fontWeight=FontWeight.Bold)
                Text("طمأنينة للقلب وذكرٌ لله في يومك",color=Color(0xFFD7C2E8),fontSize=13.sp)
                Spacer(Modifier.height(10.dp))
                Text("اقرأ الأذكار على أصابعك كما تحب؛ لا توجد سبحة إلكترونية أو عدّاد داخل التطبيق.",color=Color(0xFFD7C2E8),textAlign=TextAlign.Center,fontSize=12.sp)
            }
        }
        sections.forEach { (title,list) ->
            item {
                Card(onClick={expanded=if(expanded==title) "" else title},modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=Purple),border=BorderStroke(1.dp,if(expanded==title) Gold else PurpleLight)) {
                    Column(Modifier.padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                            Text(title,color=Gold,fontSize=19.sp,fontWeight=FontWeight.Bold)
                            Text(if(expanded==title) "−" else "+",color=Gold,fontSize=24.sp)
                        }
                        if(expanded==title) {
                            Spacer(Modifier.height(10.dp))
                            list.forEachIndexed { index,dhikr ->
                                Text(dhikr,color=Cream,fontSize=18.sp,lineHeight=32.sp,textAlign=TextAlign.Right,modifier=Modifier.fillMaxWidth().padding(vertical=10.dp))
                                if(index<list.lastIndex) HorizontalDivider(color=PurpleLight)
                            }
                        } else Text("${list.size} أذكار",color=Color(0xFFD7C2E8),fontSize=12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun QiblaScreen(padding: PaddingValues) {
    val context=LocalContext.current
    val localSettings = remember { context.getSharedPreferences("almaathen", Context.MODE_PRIVATE) }
    var city by remember {
        mutableStateOf(cities.firstOrNull { it.name == localSettings.getString("city_name", null) } ?: cities.first())
    }
    var azimuth by remember { mutableFloatStateOf(0f) }
    val lifecycleOwner=LocalLifecycleOwner.current
    val manager=remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val sensor=remember { manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) }
    DisposableEffect(lifecycleOwner,sensor) {
        val listener=object:SensorEventListener {
            override fun onSensorChanged(event:SensorEvent) {
                val rotation=FloatArray(9); val orientation=FloatArray(3)
                SensorManager.getRotationMatrixFromVector(rotation,event.values)
                SensorManager.getOrientation(rotation,orientation)
                azimuth=(Math.toDegrees(orientation[0].toDouble()).toFloat()+360f)%360f
            }
            override fun onAccuracyChanged(sensor:Sensor?,accuracy:Int) {}
        }
        val observer=LifecycleEventObserver { _,event ->
            if(event==Lifecycle.Event.ON_RESUME && sensor!=null) manager.registerListener(listener,sensor,SensorManager.SENSOR_DELAY_UI)
            if(event==Lifecycle.Event.ON_PAUSE) manager.unregisterListener(listener)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer);manager.unregisterListener(listener) }
    }
    val target=qiblaBearing(city.latitude,city.longitude)
    val direction=(target-azimuth+360f)%360f
    var cityMenu by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(padding).padding(horizontal=22.dp,vertical=18.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(16.dp)) {
        Text("اتجاه القبلة",color=Gold,fontSize=28.sp,fontWeight=FontWeight.Bold)
        Box {
            OutlinedButton(onClick={cityMenu=true},shape=RoundedCornerShape(24.dp)) { Text(city.name,color=Gold) }
            DropdownMenu(expanded=cityMenu,onDismissRequest={cityMenu=false}) {
                cities.forEach { c -> DropdownMenuItem(text={Text(c.name)},onClick={city=c;localSettings.edit().putString("city_name",c.name).apply();cityMenu=false}) }
            }
        }
        Box(Modifier.size(290.dp).background(Color(0xFF160B22),RoundedCornerShape(160.dp)),contentAlignment=Alignment.Center) {
            Canvas(Modifier.fillMaxSize().padding(10.dp)) {
                val center=androidx.compose.ui.geometry.Offset(size.width/2,size.height/2)
                val radius=size.minDimension*.47f
                drawCircle(Gold.copy(alpha=.85f),radius=radius,center=center,style=Stroke(2.dp.toPx()))
                drawCircle(PurpleLight,radius=radius*.78f,center=center,style=Stroke(1.dp.toPx()))
                for(i in 0 until 36) {
                    val angle=i*10.0*PI/180.0
                    val outer=radius*.94f
                    val inner=if(i%3==0) radius*.82f else radius*.88f
                    val start=androidx.compose.ui.geometry.Offset(center.x+(inner*cos(angle)).toFloat(),center.y+(inner*sin(angle)).toFloat())
                    val end=androidx.compose.ui.geometry.Offset(center.x+(outer*cos(angle)).toFloat(),center.y+(outer*sin(angle)).toFloat())
                    drawLine(if(i%3==0) Gold else Color(0xFF927BA4),start,end,strokeWidth=if(i%3==0) 2.dp.toPx() else 1.dp.toPx())
                }
                val a=(direction-90f)*PI/180.0
                val tip=androidx.compose.ui.geometry.Offset(center.x+(radius*.67f*cos(a)).toFloat(),center.y+(radius*.67f*sin(a)).toFloat())
                val tail=androidx.compose.ui.geometry.Offset(center.x-(radius*.23f*cos(a)).toFloat(),center.y-(radius*.23f*sin(a)).toFloat())
                drawLine(Gold,tail,tip,strokeWidth=5.dp.toPx())
                drawCircle(Gold,radius=5.dp.toPx(),center=center)
            }
            Text("🕋",fontSize=40.sp)
            Text("N",color=Color(0xFFD7C2E8),fontSize=12.sp,modifier=Modifier.align(Alignment.TopCenter).padding(top=17.dp))
        }
        Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Purple),border=BorderStroke(1.dp,Gold.copy(alpha=.6f)),shape=RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                Text("${target.toInt()}°",color=Gold,fontSize=34.sp,fontWeight=FontWeight.Bold)
                Text("زاوية القبلة من الشمال",color=Cream,fontSize=14.sp)
                Spacer(Modifier.height(6.dp))
                Text(if(sensor==null) "لا يتوفر مستشعر اتجاه في الجهاز؛ استخدم زاوية القبلة كدليل يدوي." else "اتبع المؤشر الذهبي وحرّك الهاتف أفقياً حتى يستقر.",color=Color(0xFFD7C2E8),fontSize=12.sp,textAlign=TextAlign.Center)
                Text("اتجاه الهاتف الحالي: ${azimuth.toInt()}°",color=Color(0xFFD7C2E8),fontSize=11.sp)
            }
        }
    }
}

private data class IslamicEvent(val title:String,val description:String,val month:Int?,val day:Int?,val unknown:Boolean=false)

@Composable
private fun HijriCalendarScreen(padding: PaddingValues) {
    val today=remember { HijrahDate.now() }
    val hijriText=remember(today) { DateTimeFormatter.ofPattern("d MMMM yyyy",Locale("ar")).format(today) }
    val events=listOf(
        IslamicEvent("رمضان","بداية شهر الصيام",9,1),
        IslamicEvent("أول شعبان","بداية شهر شعبان",8,1),
        IslamicEvent("عيد الفطر","1 شوال — قد يختلف حسب ثبوت الهلال",10,1),
        IslamicEvent("يوم عرفة","9 ذو الحجة",12,9),
        IslamicEvent("عيد الأضحى","10 ذو الحجة",12,10),
        IslamicEvent("أيام التشريق","11 إلى 13 ذو الحجة",12,11),
        IslamicEvent("عاشوراء","10 محرم",1,10),
        IslamicEvent("الأيام البيض","13 إلى 15 من كل شهر هجري",today.get(ChronoField.MONTH_OF_YEAR),13),
        IslamicEvent("العشر الأواخر من رمضان","تبدأ من 21 رمضان؛ وليلة القدر لا يُحدد موعدها",9,21),
        IslamicEvent("ليلة القدر","الله أعلم",null,null,true)
    )
    var selectedEvent by remember { mutableStateOf<IslamicEvent?>(null) }
    fun nextDate(e:IslamicEvent):LocalDate? {
        if(e.unknown || e.month==null || e.day==null) return null
        if (e.title == "الأيام البيض") {
            var monthDate = runCatching { HijrahDate.of(today.get(ChronoField.YEAR), today.get(ChronoField.MONTH_OF_YEAR), e.day) }.getOrNull() ?: return null
            if (monthDate.isBefore(today)) {
                val nextMonth = today.with(ChronoField.DAY_OF_MONTH, 1).plus(1, ChronoUnit.MONTHS)
                monthDate = runCatching { HijrahDate.of(nextMonth.get(ChronoField.YEAR), nextMonth.get(ChronoField.MONTH_OF_YEAR), e.day) }.getOrNull() ?: return null
            }
            return LocalDate.ofEpochDay(monthDate.toEpochDay())
        }
        var d=runCatching { HijrahDate.of(today.get(ChronoField.YEAR),e.month,e.day) }.getOrNull() ?: return null
        if(d.isBefore(today)) d=runCatching { HijrahDate.of(today.get(ChronoField.YEAR)+1,e.month,e.day) }.getOrNull() ?: return null
        return LocalDate.ofEpochDay(d.toEpochDay())
    }
    LazyColumn(Modifier.fillMaxSize().padding(padding),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        item { Text("التقويم الهجري",color=Gold,fontSize=28.sp,fontWeight=FontWeight.Bold,modifier=Modifier.fillMaxWidth(),textAlign=TextAlign.Center) }
        item {
            Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Purple),border=BorderStroke(1.dp,Gold),shape=RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                    Text("تاريخ اليوم الهجري",color=Color(0xFFD7C2E8))
                    Text(hijriText,color=Gold,fontSize=25.sp,fontWeight=FontWeight.Bold)
                    Text("قد يختلف التاريخ حسب رؤية الهلال والبلد.",color=Cream,fontSize=11.sp)
                }
            }
        }
        item { Text("المناسبات الإسلامية",color=Gold,fontSize=21.sp,fontWeight=FontWeight.Bold) }
        items(events) { event ->
            val d=nextDate(event)
            val days=d?.let { ChronoUnit.DAYS.between(LocalDate.now(),it) }
            Card(onClick={selectedEvent=event},modifier=Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Purple),border=BorderStroke(1.dp,PurpleLight),shape=RoundedCornerShape(18.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(event.title,color=Cream,fontSize=18.sp,fontWeight=FontWeight.Bold)
                        Text(event.description,color=Color(0xFFD7C2E8),fontSize=12.sp)
                    }
                    Text(if(event.unknown) "الله أعلم" else if(days!=null) "بعد $days يوم" else "التفاصيل",color=Gold,fontSize=12.sp,fontWeight=FontWeight.Bold)
                }
            }
        }
    }
    selectedEvent?.let { event ->
        val d=nextDate(event)
        val days=d?.let { ChronoUnit.DAYS.between(LocalDate.now(),it) }
        AlertDialog(onDismissRequest={selectedEvent=null},containerColor=Purple,
            title={Text(event.title,color=Gold,fontWeight=FontWeight.Bold)},
            text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text(event.description,color=Cream)
                if(event.unknown) Text("موعد ليلة القدر من علم الغيب؛ لذلك لا نعرض لها تاريخاً ولا عدّاً تنازلياً.",color=Color(0xFFD7C2E8),fontSize=13.sp)
                else if(d!=null && days!=null) {
                    Text("الموعد الميلادي المتوقع: $d",color=Color(0xFFD7C2E8),fontSize=13.sp)
                    Text(if(days==0L) "المناسبة اليوم" else "متبقي $days يوماً على المناسبة",color=Gold,fontSize=19.sp,fontWeight=FontWeight.Bold)
                    Text("الموعد تقديري وقد يتغير بحسب ثبوت الهلال.",color=Color(0xFFD7C2E8),fontSize=11.sp)
                } else Text("يتعذر حساب الموعد حالياً.",color=Cream)
            }},
            confirmButton={TextButton(onClick={selectedEvent=null}) { Text("إغلاق",color=Gold) }})
    }
}

@Composable
private fun HomeFeatureTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.heightIn(min = 112.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1028)),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.78f))
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = title, tint = Gold, modifier = Modifier.size(30.dp))
            Spacer(Modifier.height(7.dp))
            Text(title, color = Cream, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(subtitle, color = Color(0xFFD7C2E8), fontSize = 10.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun FeaturePanel(title: String, body: String) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Purple), border = BorderStroke(1.dp, Color(0xFF8C6939))) {
        Column(Modifier.padding(14.dp)) {
            Text(title, color = Gold, fontWeight = FontWeight.Bold)
            Text(body, color = Cream, fontSize = 12.sp, lineHeight = 20.sp)
        }
    }
}

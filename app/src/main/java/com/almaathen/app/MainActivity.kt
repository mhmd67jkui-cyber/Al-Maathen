package com.almaathen.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Night = Color(0xFF090511)
private val Purple = Color(0xFF21102F)
private val PurpleLight = Color(0xFF35164D)
private val Gold = Color(0xFFE9BD61)
private val Cream = Color(0xFFFFF4DE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AlMaathenApp() }
    }
}

@Composable
private fun AlMaathenApp() {
    var showWelcome by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(2600)
        showWelcome = false
    }
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold,
            secondary = Color(0xFFB78BE0),
            background = Night,
            surface = Purple,
            onPrimary = Night,
            onBackground = Cream,
            onSurface = Cream
        )
    ) {
        if (showWelcome) WelcomeScreen() else MainHome()
    }
}

@Composable
private fun WelcomeScreen() {
    val transition = rememberInfiniteTransition(label = "welcome-spinner")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spinner-angle"
    )
    Box(
        modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF08051A), Color(0xFF1C0B31), Night))
        ).padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("☾", color = Gold, fontSize = 54.sp)
            Text("المآذن", color = Gold, fontSize = 42.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text("مرحباً بك في تطبيق المآذن", color = Cream, fontSize = 20.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(14.dp))
            Text(
                "نسأل الله أن يتقبّل هذا العمل، وأن يجعله خالصاً لوجهه الكريم",
                color = Color(0xFFD9C9E8), fontSize = 13.sp, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(26.dp))
            Text(
                "﴿ إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَوْقُوتًا ﴾",
                color = Gold, fontSize = 17.sp, textAlign = TextAlign.Center, lineHeight = 30.sp
            )
            Text("سورة النساء • الآية 103", color = Color(0xFFC9B7D7), fontSize = 12.sp)
            Spacer(Modifier.height(34.dp))
            CircularProgressIndicator(
                progress = { 0.78f },
                modifier = Modifier.size(54.dp).rotate(angle),
                color = Gold,
                trackColor = PurpleLight,
                strokeWidth = 4.dp
            )
            Spacer(Modifier.height(18.dp))
            Text("محمد البدري", color = Cream, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun MainHome() {
    var selected by remember { mutableStateOf("الرئيسية") }
    var showPrevious by remember { mutableStateOf(false) }
    val nav = listOf("الرئيسية", "القرآن", "الأذكار", "المزيد")
    Scaffold(
        containerColor = Night,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF130B20), contentColor = Gold) {
                nav.forEach { item ->
                    NavigationBarItem(
                        selected = selected == item,
                        onClick = { selected = item },
                        label = { Text(item, fontSize = 11.sp) },
                        icon = {
                            Icon(
                                when (item) {
                                    "الرئيسية" -> Icons.Default.Home
                                    "القرآن" -> Icons.Default.MenuBook
                                    "الأذكار" -> Icons.Default.Star
                                    else -> Icons.Default.MoreHoriz
                                }, contentDescription = item
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Gold,
                            selectedTextColor = Gold,
                            indicatorColor = PurpleLight,
                            unselectedIconColor = Color.LightGray,
                            unselectedTextColor = Color.LightGray
                        )
                    )
                }
            }
        }
    ) { padding ->
        when (selected) {
            "الرئيسية" -> HomeContent(
                padding = padding,
                showPrevious = showPrevious,
                onPrayerCardClick = { showPrevious = !showPrevious }
            )
            "القرآن" -> SimpleSection("القرآن الكريم", "فهرس السور والقراءة والتلاوات ستُربط بمحتوى قرآني موثوق.")
            "الأذكار" -> SimpleSection("الأذكار", "أذكار يومية ومناسبات للقراءة. لا توجد سبحة أو أداة عدّ إلكترونية.")
            else -> SimpleSection("المزيد", "القبلة • التقويم الهجري • المفضلة • الإعدادات والتنبيهات")
        }
    }
}

@Composable
private fun HomeContent(padding: PaddingValues, showPrevious: Boolean, onPrayerCardClick: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Notifications, contentDescription = "التنبيهات", tint = Gold)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("☾  المآذن", color = Gold, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("ليبيا", color = Color(0xFFD7C2E8), fontSize = 12.sp)
                }
                Icon(Icons.Default.Settings, contentDescription = "الإعدادات", tint = Gold)
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Purple),
                border = BorderStroke(1.dp, Gold)
            ) {
                Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (showPrevious) "الصلاة السابقة" else "الصلاة القادمة", color = Cream, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(if (showPrevious) "—" else "— : —", color = Gold, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (showPrevious) "اضبط الموقع لعرض الصلاة السابقة والوقت المنقضي" else "اضبط الموقع وطريقة الحساب لعرض العدّ التنازلي",
                        color = Color(0xFFD6C5E3), fontSize = 12.sp, textAlign = TextAlign.Center
                    )
                    TextButton(onClick = onPrayerCardClick) {
                        Text(if (showPrevious) "عرض الصلاة القادمة" else "عرض الصلاة السابقة", color = Gold)
                    }
                    HorizontalDivider(color = Color(0xFF76558B))
                    listOf("الفجر", "الظهر", "العصر", "المغرب", "العشاء").forEach { prayer ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("—:—", color = Gold, fontWeight = FontWeight.SemiBold)
                            Text(prayer, color = Cream)
                        }
                    }
                }
            }
        }
        item {
            FeatureCard("القرآن الكريم", "قراءة القرآن الكريم والتلاوات", Icons.Default.MenuBook)
        }
        item {
            FeatureCard("الأذكار", "أذكار يومية للقراءة • العدّ بالأصابع", Icons.Default.Star)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FeatureCard("التقويم الهجري", "المناسبات الإسلامية", Icons.Default.CalendarMonth, Modifier.weight(1f))
                FeatureCard("القبلة", "تحديد اتجاه القبلة", Icons.Default.Explore, Modifier.weight(1f))
            }
        }
        item {
            Text(
                "المواقيت ستظهر بعد إعداد الموقع وطريقة الحساب.",
                color = Color(0xFFBDAACD), fontSize = 11.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun FeatureCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Purple),
        border = BorderStroke(1.dp, Color(0xFF9B7135))
    ) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = title, tint = Gold, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, color = Cream, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(subtitle, color = Color(0xFFD0BEDD), fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun SimpleSection(title: String, description: String) {
    Column(
        Modifier.fillMaxSize().background(Night).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, color = Gold, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Text(description, color = Cream, textAlign = TextAlign.Center, fontSize = 16.sp, lineHeight = 26.sp)
        Spacer(Modifier.height(18.dp))
        Text("هذه النسخة الأولى من الواجهة؛ ستُستكمل الوظائف والبيانات الموثوقة في مراحل التنفيذ التالية.", color = Color(0xFFBDAACD), textAlign = TextAlign.Center, fontSize = 12.sp)
    }
}

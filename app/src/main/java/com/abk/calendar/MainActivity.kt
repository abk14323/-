package com.abk.calendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Lavender = Color(0xFF6750A4)
private val OnLavender = Color(0xFFFFFFFF)
private val SurfaceTint = Color(0xFFEADDFF)
private val Page = Color(0xFFF7F5FC)
private val Ink = Color(0xFF1D1B20)
private val Muted = Color(0xFF77727F)
private val StartDate = LocalDate.of(2026, 11, 27)
private val EndDate = LocalDate.of(2027, 1, 1)
private val Today = LocalDate.of(2026, 11, 27)
private val Months = listOf(YearMonth.of(2026, 11), YearMonth.of(2026, 12), YearMonth.of(2027, 1))
private val ru = Locale("ru", "RU")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CalendarApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarApp() {
    var monthIndex by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf(Today) }
    val month = Months[monthIndex]
    val monthTitle = month.atDay(1).format(DateTimeFormatter.ofPattern("LLLL yyyy", ru))
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(ru) else it.toString() }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Lavender, onPrimary = OnLavender, secondaryContainer = SurfaceTint,
            background = Page, surface = Color.White, onSurface = Ink
        )
    ) {
        Scaffold(containerColor = Page) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = SurfaceTint, shape = RoundedCornerShape(18.dp)) {
                        Icon(Icons.Default.CalendarMonth, null, tint = Lavender, modifier = Modifier.padding(12.dp).size(28.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Мой календарь", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text("27 ноября 2026 — 1 января 2027", fontSize = 12.sp, color = Muted)
                    }
                }

                Surface(shape = RoundedCornerShape(28.dp), color = Color.White, shadowElevation = 1.dp) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(monthTitle, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                                Text("Выбери дату", fontSize = 13.sp, color = Muted)
                            }
                            IconButton(onClick = { if (monthIndex > 0) monthIndex-- }, enabled = monthIndex > 0) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Предыдущий месяц")
                            }
                            IconButton(onClick = { if (monthIndex < Months.lastIndex) monthIndex++ }, enabled = monthIndex < Months.lastIndex) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, "Следующий месяц")
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс").forEach {
                                Text(it, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                        val firstOffset = (month.atDay(1).dayOfWeek.value - 1)
                        val dayCells: List<LocalDate?> = buildList {
                            repeat(firstOffset) { add(null) }
                            for (day in 1..month.lengthOfMonth()) add(month.atDay(day))
                        }
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(7),
                            modifier = Modifier.fillMaxWidth().height(if (dayCells.size > 35) 300.dp else 260.dp),
                            userScrollEnabled = false,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            items(dayCells) { date ->
                                if (date == null) {
                                    Box(Modifier.aspectRatio(1f))
                                } else {
                                    val enabled = date >= StartDate && date <= EndDate
                                    val isSelected = date == selected
                                    val isToday = date == Today
                                    Box(
                                        modifier = Modifier.aspectRatio(1f).padding(2.dp)
                                            .clip(CircleShape)
                                            .background(when { isSelected -> Lavender; isToday -> SurfaceTint; else -> Color.Transparent })
                                            .clickable(enabled = enabled) { selected = date },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            date.dayOfMonth.toString(),
                                            color = when { !enabled -> Color(0xFFD0CDD4); isSelected -> Color.White; isToday -> Lavender; else -> Ink },
                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Surface(color = SurfaceTint.copy(alpha = 0.65f), shape = RoundedCornerShape(24.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Выбранная дата", color = Lavender, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(selected.format(DateTimeFormatter.ofPattern("d MMMM yyyy", ru)), color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text(if (selected == Today) "Сегодня" else selected.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, ru).replaceFirstChar { it.titlecase(ru) }, color = Muted, fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("Календарь ограничен выбранным периодом", modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), textAlign = TextAlign.Center, color = Muted, fontSize = 11.sp)
            }
        }
    }
}

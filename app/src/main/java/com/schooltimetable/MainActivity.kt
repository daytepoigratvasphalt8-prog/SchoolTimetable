package com.schooltimetable

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.lifecycleScope
import com.schooltimetable.data.Timetable
import com.schooltimetable.widget.TimetableWidget
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch { TimetableWidget().updateAll(this@MainActivity) }
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize(), color = Color(0xFFF4F6F5)) {
                    TimetableScreen()
                }
            }
        }
    }
}

@Composable
private fun TimetableScreen() {
    val today = LocalDate.now()
    val lessons = Timetable.todayLessons(today)
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("РАСПИСАНИЕ", fontSize = 13.sp, color = Color(0xFF68736D), fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(Timetable.dayName(today.dayOfWeek), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF14221A))
        Spacer(Modifier.height(8.dp))
        Text(Timetable.status(LocalTime.now(), today), fontSize = 14.sp, color = Color(0xFF168A50))
        Spacer(Modifier.height(18.dp))
        if (lessons.isEmpty()) {
            Text("Сегодня можно отдохнуть. Уроков нет.", color = Color(0xFF526057))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(lessons) { index, lesson ->
                    Row(
                        Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp)).padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("${index + 1}. ${lesson.subject}", fontWeight = FontWeight.SemiBold, color = Color(0xFF17231C))
                            Text("${lesson.start} — ${lesson.end}", fontSize = 12.sp, color = Color(0xFF758078))
                        }
                    }
                }
            }
        }
    }
}

package com.schooltimetable.widget

import androidx.compose.runtime.Composable
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.defaultWeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.glance.unit.DpSize
import androidx.glance.unit.dp
import androidx.glance.unit.sp
import androidx.compose.ui.graphics.Color
import com.schooltimetable.MainActivity
import com.schooltimetable.data.Timetable
import java.time.LocalDate
import java.time.LocalTime

class TimetableWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Responsive(setOf(DpSize(220.dp, 110.dp), DpSize(220.dp, 230.dp)))

    override suspend fun provideGlance(context: android.content.Context, id: GlanceId) {
        provideContent { WidgetContent() }
    }

    @Composable
    private fun WidgetContent() {
        val compact = LocalSize.current.height < 170.dp
        val today = LocalDate.now()
        val lessons = Timetable.todayLessons(today)
        val now = LocalTime.now()
        val activeIndex = lessons.indexOfFirst { now >= it.start && now < it.end }

        Column(
            modifier = GlanceModifier.fillMaxSize().background(Color(0xFF111A17))
                .cornerRadius(20.dp).clickable(actionStartActivity<MainActivity>()).padding(12.dp),
            verticalAlignment = Alignment.Vertical.Top,
            horizontalAlignment = Alignment.Horizontal.Start
        ) {
            Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Vertical.CenterVertically) {
                Text("РАСПИСАНИЕ", style = TextStyle(color = ColorProvider(Color(0xFF91A49A)), fontSize = 10.sp, fontWeight = FontWeight.Bold))
                Spacer(GlanceModifier.defaultWeight())
                Text(Timetable.dayName(today.dayOfWeek).uppercase(), style = TextStyle(color = ColorProvider(Color(0xFF34D17B)), fontSize = 10.sp, fontWeight = FontWeight.Bold))
            }
            Spacer(GlanceModifier.height(6.dp))
            Text(Timetable.status(now, today), style = TextStyle(color = ColorProvider(Color.White), fontSize = if (compact) 15.sp else 13.sp, fontWeight = FontWeight.Bold), maxLines = 1)
            if (compact) {
                val focus = Timetable.currentOrNext(now, today)
                Spacer(GlanceModifier.height(4.dp))
                Text(focus?.subject ?: "На сегодня всё", style = TextStyle(color = ColorProvider(Color(0xFFB7C4BD)), fontSize = 12.sp), maxLines = 1)
                if (focus != null) {
                    Text("${focus.start} — ${focus.end}", style = TextStyle(color = ColorProvider(Color(0xFF718078)), fontSize = 10.sp))
                }
            } else if (lessons.isEmpty()) {
                Spacer(GlanceModifier.height(8.dp))
                Text("Уроков нет — отдыхай!", style = TextStyle(color = ColorProvider(Color(0xFFB7C4BD)), fontSize = 13.sp))
            } else {
                Spacer(GlanceModifier.height(8.dp))
                lessons.forEachIndexed { index, lesson ->
                    val selected = index == activeIndex
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().padding(vertical = 3.dp)
                            .background(if (selected) Color(0xFF203D2D) else Color(0xFF18231E))
                            .cornerRadius(8.dp).padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.Vertical.CenterVertically
                    ) {
                        Text("${index + 1}", style = TextStyle(color = ColorProvider(if (selected) Color(0xFF34D17B) else Color(0xFF7E9186)), fontSize = 10.sp, fontWeight = FontWeight.Bold))
                        Spacer(GlanceModifier.height(1.dp))
                        Text(lesson.subject, modifier = GlanceModifier.defaultWeight(), style = TextStyle(color = ColorProvider(Color(0xFFEAF2ED)), fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal), maxLines = 1)
                        Text(lesson.start.toString(), style = TextStyle(color = ColorProvider(Color(0xFF9BAC9F)), fontSize = 9.sp))
                    }
                }
            }
        }
    }
}

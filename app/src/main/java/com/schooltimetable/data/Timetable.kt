package com.schooltimetable.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class Lesson(val subject: String, val start: LocalTime, val end: LocalTime)

object Timetable {
    private fun lesson(subject: String, start: String, end: String) =
        Lesson(subject, LocalTime.parse(start), LocalTime.parse(end))

    val days: Map<DayOfWeek, List<Lesson>> = mapOf(
        DayOfWeek.MONDAY to listOf(
            lesson("Разговоры о важном", "11:10", "11:50"),
            lesson("Английский", "11:55", "12:35"),
            lesson("Биология", "12:40", "13:20"),
            lesson("Геометрия", "13:40", "14:20"),
            lesson("Литература", "14:25", "15:05"),
            lesson("Литература", "15:10", "15:50"),
            lesson("Индивидуальный проект", "15:55", "16:35")
        ),
        DayOfWeek.TUESDAY to listOf(
            lesson("Уч. курс: Рац. и иррац. задачи", "11:10", "11:50"),
            lesson("Русский язык", "11:55", "12:35"),
            lesson("Информатика", "12:40", "13:20"),
            lesson("Химия", "13:40", "14:20"),
            lesson("Уч. курс: Рац. и иррац. задачи", "14:25", "15:05"),
            lesson("Обществознание", "15:10", "15:50"),
            lesson("Обществознание", "15:55", "16:35")
        ),
        DayOfWeek.WEDNESDAY to listOf(
            lesson("Физкультура", "11:10", "11:50"),
            lesson("Английский", "11:55", "12:35"),
            lesson("Литература", "12:40", "13:20"),
            lesson("История", "13:40", "14:20"),
            lesson("История", "14:25", "15:05"),
            lesson("Алгебра", "15:10", "15:50"),
            lesson("Алгебра", "15:55", "16:35")
        ),
        DayOfWeek.THURSDAY to listOf(
            lesson("Вероятность и статистика", "11:10", "11:50"),
            lesson("Физика", "11:55", "12:35"),
            lesson("Русский язык", "12:40", "13:20"),
            lesson("Литература", "13:40", "14:20"),
            lesson("Уч. курс: Химия", "14:25", "15:05"),
            lesson("Обществознание", "15:10", "15:50"),
            lesson("Обществознание", "15:55", "16:35")
        ),
        DayOfWeek.FRIDAY to listOf(
            lesson("Английский", "11:10", "11:50"),
            lesson("Физика", "11:55", "12:35"),
            lesson("Геометрия", "12:40", "13:20"),
            lesson("География", "13:40", "14:20"),
            lesson("Уч. курс по русскому языку", "14:25", "15:05"),
            lesson("Физкультура", "15:10", "15:50")
        )
    )

    val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun todayLessons(date: LocalDate = LocalDate.now()): List<Lesson> =
        days[date.dayOfWeek].orEmpty()

    fun dayName(day: DayOfWeek): String = when (day) {
        DayOfWeek.MONDAY -> "Понедельник"
        DayOfWeek.TUESDAY -> "Вторник"
        DayOfWeek.WEDNESDAY -> "Среда"
        DayOfWeek.THURSDAY -> "Четверг"
        DayOfWeek.FRIDAY -> "Пятница"
        DayOfWeek.SATURDAY -> "Суббота"
        DayOfWeek.SUNDAY -> "Воскресенье"
    }

    fun status(now: LocalTime = LocalTime.now(), date: LocalDate = LocalDate.now()): String {
        val lessons = todayLessons(date)
        if (lessons.isEmpty()) return "Выходной"
        val current = lessons.firstOrNull { now >= it.start && now < it.end }
        if (current != null) {
            val left = java.time.Duration.between(now, current.end).toMinutes().coerceAtLeast(0)
            return "Идёт урок · осталось $left мин."
        }
        val next = lessons.firstOrNull { now < it.start }
        if (next != null) {
            val minutes = java.time.Duration.between(now, next.start).toMinutes().coerceAtLeast(0)
            return if (lessons.any { now >= it.end && it.end < next.start }) {
                "Перемена · следующий через $minutes мин."
            } else {
                "До первого урока $minutes мин."
            }
        }
        return "Уроки закончились"
    }

    fun currentOrNext(now: LocalTime = LocalTime.now(), date: LocalDate = LocalDate.now()): Lesson? {
        val lessons = todayLessons(date)
        return lessons.firstOrNull { now >= it.start && now < it.end }
            ?: lessons.firstOrNull { now < it.start }
    }
}

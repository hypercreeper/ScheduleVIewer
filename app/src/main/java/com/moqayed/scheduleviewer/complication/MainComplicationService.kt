package com.moqayed.scheduleviewer.complication

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.CountDownTimeReference
import androidx.wear.watchface.complications.data.MonochromaticImage
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.RangedValueComplicationData
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.data.TimeDifferenceComplicationText
import androidx.wear.watchface.complications.data.TimeDifferenceStyle
import androidx.wear.watchface.complications.data.TimeRange
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import com.moqayed.scheduleviewer.presentation.MainActivity
import com.moqayed.scheduleviewer.presentation.MainActivity.Companion.AppDatabase
import com.moqayed.scheduleviewer.presentation.MainActivity.Companion.Subject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import kotlin.properties.Delegates

/**
 * Skeleton for complication data source that returns short text.
 */
class MainComplicationService : SuspendingComplicationDataSourceService() {

    fun convertToUnix(timeString: String): Long {
        val formatter = DateTimeFormatter.ofPattern("h:mm a")
        val time = LocalDateTime.of(
            LocalDate.now(),
            formatter.parse(timeString, java.time.LocalTime::from)
        )
        return time.atZone(ZoneId.systemDefault()).toEpochSecond()
    }
    fun currentUnixTime(): Long {
        val time = LocalDateTime.of(
            LocalDate.now(),
            LocalTime.now()
        )
        return time.atZone(ZoneId.systemDefault()).toEpochSecond()
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData? {

        var db = Room.databaseBuilder(this, AppDatabase::class.java, "Subjects").build()
        var subjectDao = db.subjectDao()
        var subject = subjectDao.getAllSubjects()[0]
        return createComplicationData(0f, 1f, 0.3f, subject.name, subject.location)
    }

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData {
//        return createComplicationData(0, Instant.parse("2025-9-01T17:00:00.00Z").toEpochMilli(), "UWRT150", "Writing Seminar")
        var db = Room.databaseBuilder(this, AppDatabase::class.java, "Subjects").build()
        var subjectDao = db.subjectDao()
//        var subjects = subjectDao.getAllSubjects()
        val notSortedSubjects = withContext(Dispatchers.IO) {
            db.subjectDao().getAllSubjects()
        }
        val subjects = notSortedSubjects.sortedBy { convertToUnix(it.startTime) }

        var calendar = Calendar.getInstance()
        var day = calendar.get(Calendar.DAY_OF_WEEK)
        var hour = calendar.get(Calendar.HOUR)
        var minute = calendar.get(Calendar.MINUTE)
        var AMPM = calendar.get(Calendar.AM_PM)
        var selectedSubject: Subject? = null
        var upcomingMode = false
        var i = 0
        for(subject in subjects) {
            var start = convertToUnix(subject.startTime)
            var end = convertToUnix(subject.endTime)
            var current = currentUnixTime()
            selectedSubject = null
            if(start <= current && current <= end)  {
                upcomingMode = false
                if(subject.daym == true && day == 2) {
                    selectedSubject = subject
                    break
                }
                if(subject.dayt == true && day == 3) {
                    selectedSubject = subject
                    break
                }
                if(subject.dayw == true && day == 4) {
                    selectedSubject = subject
                    break
                }
                if(subject.dayr == true && day == 5) {
                    selectedSubject = subject
                    break
                }
                if(subject.dayf == true && day == 6) {
                    selectedSubject = subject
                    break
                }
                if(subject.days == true && day == 7) {
                    selectedSubject = subject
                    break
                }
                if(subject.dayu == true && day == 1) {
                    selectedSubject = subject
                    break
                }

            }
            i++
        }
        if(selectedSubject != null) {
            var start = convertToUnix(selectedSubject.startTime)
            var end = convertToUnix(selectedSubject.endTime)
            var current = currentUnixTime()
//            var percent = ((current)/end) * 100
            return createComplicationData(
                start.toFloat(),
                end.toFloat(),
                current.toFloat(),
                selectedSubject!!.name,
                selectedSubject!!.location,
            )
        }
        else {
            var j = 0
            var found = false
            var filteredSubjects: List<Subject> = listOf()
            for(subject in subjects) {
                if(subject.daym == true && day == 2) {
                    filteredSubjects += subject
                }
                if(subject.dayt == true && day == 3) {
                    filteredSubjects += subject
                }
                if(subject.dayw == true && day == 4) {
                    filteredSubjects += subject
                }
                if(subject.dayr == true && day == 5) {
                    filteredSubjects += subject
                }
                if(subject.dayf == true && day == 6) {
                    filteredSubjects += subject
                }
                if(subject.days == true && day == 7) {
                    filteredSubjects += subject
                }
                if(subject.dayu == true && day == 1) {
                    filteredSubjects += subject
                }
            }
            for(subject in filteredSubjects) {
                var start = convertToUnix(subject.startTime)
                var end = convertToUnix(subject.endTime)
                var current = currentUnixTime()
                if((current + 2000) >= start && end > current) {
                    found = true
                    break
                }
                j++
            }
            if(found) {
                var nextstart = convertToUnix(filteredSubjects[j].startTime)
                var prevend: Long = 0
                if(j > 0) {
                    prevend = convertToUnix(filteredSubjects[j - 1].endTime)
                }
                else {
                    prevend = currentUnixTime()-2000
                }
                var current = currentUnixTime()
                return createComplicationDataUpcoming(
                    nextstart.toFloat(),
                    prevend.toFloat(),
                    current.toFloat(),
                    filteredSubjects[j].name,
                    filteredSubjects[j].location
                )
            }
            else {
                return createComplicationData(
                    0f,
                    1f,
                    0f,
                    "Break", ""
                )
            }
        }
    }
    private fun createComplicationData(startTime: Long, endTime: Long, sessionName: String): RangedValueComplicationData {
        TimeDifferenceComplicationText.Builder(TimeDifferenceStyle.SHORT_SINGLE_UNIT, CountDownTimeReference(Instant.ofEpochMilli(endTime)))
        return RangedValueComplicationData.Builder(0f, 0f, 0f, PlainComplicationText.Builder(sessionName).build())
            .setTitle(PlainComplicationText.Builder(sessionName).build())
            .build()
    }
    private fun createComplicationData(startTime: Float, endTime: Float, value: Float, sessionName: String, sessionLocation: String): RangedValueComplicationData {
        return RangedValueComplicationData.Builder(value, startTime, endTime, PlainComplicationText.Builder(sessionName).build())
            .setTitle(PlainComplicationText.Builder(sessionName).build())
            .setText(PlainComplicationText.Builder(sessionLocation).build())
            .build()
    }
    private fun createComplicationDataUpcoming(nextStartTime: Float, prevEndTime: Float, value: Float, sessionName: String,sessionLocation: String): RangedValueComplicationData {
        var icon = android.graphics.drawable.Icon.createWithResource(this, com.moqayed.scheduleviewer.R.drawable.outline_timer_24)
        return RangedValueComplicationData.Builder(value, prevEndTime, nextStartTime, PlainComplicationText.Builder(sessionName).build())
            .setTitle(PlainComplicationText.Builder(sessionName).build())
            .setText(PlainComplicationText.Builder(sessionLocation).build())
            .setMonochromaticImage(MonochromaticImage.Builder(icon).build())
            .build()
    }

}
/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter to find the
 * most up to date changes to the libraries and their usages.
 */

package com.moqayed.scheduleviewer.presentation

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.tooling.preview.devices.WearDevices
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import com.moqayed.scheduleviewer.R
import com.moqayed.scheduleviewer.complication.MainComplicationService
import com.moqayed.scheduleviewer.presentation.theme.ScheduleVIewerTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldLineLimits.SingleLine
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material.*
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.compose.layout.ScalingLazyColumnState
import com.google.android.horologist.compose.layout.ScreenScaffold
import com.google.android.horologist.compose.layout.rememberResponsiveColumnState
import com.moqayed.scheduleviewer.presentation.MainActivity.Companion.Subject
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Label
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.navigation.NavOptionsBuilder
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import androidx.wear.input.RemoteInputIntentHelper
import androidx.wear.input.wearableExtender
import com.moqayed.scheduleviewer.complication.ComplicationUpdateReceiver
import com.moqayed.scheduleviewer.presentation.MainActivity.Companion.AppDatabase
import com.moqayed.scheduleviewer.presentation.MainActivity.Companion.CDSUR
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.file.WatchEvent
import kotlin.collections.plus
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    companion object {
        lateinit var CDSUR: ComplicationDataSourceUpdateRequester
        @Entity
        data class Subject(
            @PrimaryKey val id: Int,
            val name: String,
            val startTime: String,
            val endTime: String,
            val daym: Boolean,
            val dayt: Boolean,
            val dayw: Boolean,
            val dayr: Boolean,
            val dayf: Boolean,
            val days: Boolean,
            val dayu: Boolean,
            val location: String
        )
        @Dao
        interface SubjectDao {
            @Query("SELECT * FROM Subject")
            fun getAllSubjects(): List<Subject>

            @Insert(onConflict = OnConflictStrategy.REPLACE)
            fun insertSubjects(subjects: List<Subject>)

            @Query("DELETE FROM Subject")
            fun clearSubjects()

        }
        @Database(entities = [Subject::class], version = 1)
        abstract class AppDatabase : RoomDatabase() {
            abstract fun subjectDao(): SubjectDao
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        super.onCreate(savedInstanceState)

        setTheme(android.R.style.Theme_DeviceDefault)

        setContent {
//            WearApp("Android")
            SubjectsScreen(this)
        }
        CDSUR = ComplicationDataSourceUpdateRequester.create(this, ComponentName(this, MainComplicationService::class.java))
        CDSUR.requestUpdateAll()

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, ComplicationUpdateReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            0,
            intent,
            PendingIntent.FLAG_MUTABLE
        )

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis(),
            1000,
            pendingIntent
        )
    }
}
@Composable
fun TimePicker(pickerGroupState: PickerGroupState, pickerStateHour: PickerState, pickerStateMinute: PickerState, pickerStateAMPM: PickerState, pickerStateAMPMContentDescription: State<String>) {

}

@Composable
fun TextInput(
    placeholder: String,
    value: String?,
    onChange: (value: String) -> Unit,
) {
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            it.data?.let { data ->
                val results: Bundle = RemoteInput.getResultsFromIntent(data)
                val newValue: CharSequence? = results.getCharSequence(placeholder)
                onChange(newValue.toString())
            }
        }
    Column {
        Chip(
            label = { Text(if (value == null || value.isEmpty()) placeholder else value) },
            onClick = {
                val intent: Intent = RemoteInputIntentHelper.createActionRemoteInputIntent();
                val remoteInputs: List<RemoteInput> = listOf(
                    RemoteInput.Builder(placeholder)
                        .setLabel(placeholder)
                        .wearableExtender {
                            setEmojisAllowed(false)
                            setInputActionType(EditorInfo.IME_ACTION_DONE)
                        }.build()
                )

                RemoteInputIntentHelper.putRemoteInputsExtra(intent, remoteInputs)

                launcher.launch(intent)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 30.dp, end = 30.dp, bottom = 20.dp, top = 20.dp)
        )
    }
}
var subjects by mutableStateOf<List<Subject>>(listOf())

@OptIn(ExperimentalHorologistApi::class, ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class
)
@Composable
fun SubjectsScreen(context: Context? = null) {
    var db: RoomDatabase? = null
    var subjectDao: MainActivity.Companion.SubjectDao? = null
    if(context != null) {
        db = Room.databaseBuilder(context, AppDatabase::class.java, "Subjects").build()
        subjectDao = db.subjectDao()
        LaunchedEffect(subjects) {
            CoroutineScope(Dispatchers.IO).launch {
                subjects = subjectDao.getAllSubjects()
            }
        }
    }
    var showDialog by remember { mutableStateOf(false) }
    var selectedSubject by remember { mutableStateOf<Subject?>(null) }
    val columnState = rememberResponsiveColumnState(
        // ...
        // ...

        rotaryMode = ScalingLazyColumnState.RotaryMode.Snap
    )
    val openAlertDialog = remember { mutableStateOf(false) }
    val openEditDialog = remember { mutableStateOf(false) }
    val startTimePickerDialog = remember { mutableStateOf(false) }
    val endTimePickerDialog = remember { mutableStateOf(false) }
    val items = listOf("AM", "PM")
    val hours = listOf(1,2,3,4,5,6,7,8,9,10,11,12)

    var startTimePickerLabel by remember { mutableStateOf("00:00 AM") }
    var endTimePickerLabel by remember {  mutableStateOf("00:00 AM") }
    val pickerGroupStateS = rememberPickerGroupState()
    var pickerStateHourS = rememberPickerState(hours.size)
    var pickerStateMinuteS = rememberPickerState(initialNumberOfOptions = 60)

    var pickerStateAMPMS = rememberPickerState(items.size, repeatItems = false)
    var contentDescriptionAMPMS = remember { derivedStateOf { "${pickerStateAMPMS.selectedOption + 1}" } }

    val pickerGroupStateE = rememberPickerGroupState()
    var pickerStateHourE = rememberPickerState(hours.size)
    var pickerStateMinuteE = rememberPickerState(initialNumberOfOptions = 60)
    var pickerStateAMPME = rememberPickerState(items.size, repeatItems = false)
    var contentDescriptionAMPME = remember { derivedStateOf { "${pickerStateAMPME.selectedOption + 1}" } }

    var courseName = remember { mutableStateOf("")}
    var courseLocation = remember { mutableStateOf("")}

    var Daym = remember { mutableStateOf(false) }
    var Dayt = remember { mutableStateOf(false) }
    var Dayw = remember { mutableStateOf(false) }
    var Dayr = remember { mutableStateOf(false) }
    var Dayf = remember { mutableStateOf(false) }
    var Days = remember { mutableStateOf(false) }
    var Dayu = remember { mutableStateOf(false) }
    var returningFromTimePicker = false
    val navController = rememberSwipeDismissableNavController()
    SwipeDismissableNavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            ScreenScaffold(scrollState = columnState) {
                ScalingLazyColumn {
                    item {
                        Button(
                            onClick = {
                                navController.navigate("add_course_dialog")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 30.dp)
                        ) {
//            Icon(, contentDescription = "Add")
                            Spacer(Modifier.width(4.dp))
                            Text("Add Subject")
                        }
                    }
                    items(items = subjects, itemContent = {
                        SubjectItem(
                            subject = it,
                            onLongPress = {
                                selectedSubject = it
                                navController.navigate("subject_options_menu")
                            }
                        )
                    })
                }
            }
        }
        composable("add_course_dialog") {
            var db: RoomDatabase? = null
            var subjectDao: MainActivity.Companion.SubjectDao? = null
            if(context != null) {
                db = Room.databaseBuilder(context, AppDatabase::class.java, "Subjects").build()
                subjectDao = db.subjectDao()
                LaunchedEffect(subjects) {
                    CoroutineScope(Dispatchers.IO).launch {
                        subjects = subjectDao.getAllSubjects()
                        if(!returningFromTimePicker) {
                            pickerStateHourS.scrollToOption(0)
                            pickerStateMinuteS.scrollToOption(0)
                            pickerStateAMPMS.scrollToOption(0)

                            pickerStateHourE.scrollToOption(0)
                            pickerStateMinuteE.scrollToOption(0)
                            pickerStateAMPME.scrollToOption(0)
                        }
                    }
                }
            }
            if(!returningFromTimePicker) {
                var CourseStartTime = "1:00 PM"
                var CourseEndTime = "1:00 PM"
                startTimePickerLabel = CourseStartTime
                endTimePickerLabel = CourseEndTime

                courseName.value = ""
                courseLocation.value = ""

                Daym.value = false
                Dayt.value = false
                Dayw.value = false
                Dayr.value = false
                Dayf.value = false
                Days.value = false
                Dayu.value = false
            }
            ScreenScaffold(modifier = Modifier.background(MaterialTheme.colors.background)) {
                LazyColumn {
                    item {
                        TextInput(
                            "Course Name",
                            value = courseName.value,
                            onChange = { courseName.value = it },
                        )
//                            BasicTextField(
//                                lineLimits = SingleLine,
////                                label = { Text("Course Name") },
//                                modifier = Modifier.fillMaxWidth().padding(start = 30.dp, end = 30.dp, bottom = 20.dp, top = 20.dp ),
//                                state = courseName
//                            )
                    }
                    item {
                        Row {
                            ToggleButton(checked = Daym.value, onCheckedChange = {Daym.value = !Daym.value}) { Text("M") }
                            ToggleButton(checked = Dayt.value, onCheckedChange = {Dayt.value = !Dayt.value}) { Text("T") }
                            ToggleButton(checked = Dayw.value, onCheckedChange = {Dayw.value = !Dayw.value}) { Text("W") }
                            ToggleButton(checked = Dayr.value, onCheckedChange = {Dayr.value = !Dayr.value}) { Text("R") }
                            ToggleButton(checked = Dayf.value, onCheckedChange = {Dayf.value = !Dayf.value}) { Text("F") }
                            ToggleButton(checked = Days.value, onCheckedChange = {Days.value = !Days.value}) { Text("S") }
                            ToggleButton(checked = Dayu.value, onCheckedChange = {Dayu.value = !Dayu.value}) { Text("U") }
                        }
                    }
                    item {
                        Row {
                            Button(onClick = {
                                navController.navigate("start_time_picker")
                            },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 30.dp, end = 5.dp)
                            ) { Text(text=startTimePickerLabel) }
                            Button(onClick = {
                                navController.navigate("end_time_picker")
                            },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 5.dp, end = 30.dp)
                            ) { Text(text=endTimePickerLabel) }

                        }
                    }
                    item {
                        TextInput(
                            "Location",
                            value = courseLocation.value,
                            onChange = { courseLocation.value = it }
                        )
//                            BasicTextField(
////                                value = courseLocation,
//                                lineLimits = SingleLine,
////                                label = { Text("Location") },
//                                modifier = Modifier.fillMaxWidth().padding(start = 30.dp, end = 30.dp, bottom = 20.dp, top = 20.dp ),
//                                state = courseLocation
//                            )

                    }
                    item {
                        Row(modifier = Modifier.padding(bottom = 30.dp)) {
                            Button(onClick = {
                                navController.navigate("home")
                            },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 30.dp, end = 5.dp)
                            ) { Text("Cancel") }
                            Button(onClick = {
                                CoroutineScope(Dispatchers.IO).launch {
                                    var tempsubjects = subjectDao?.getAllSubjects()
                                    tempsubjects = tempsubjects?.plus(
                                        Subject(
                                            Random.nextInt(10000),
                                            courseName.value,
                                            startTimePickerLabel.toString(),
                                            endTimePickerLabel.toString(),
                                            Daym.value,Dayt.value,Dayw.value,Dayr.value,Dayf.value,Days.value,Dayu.value,
                                            courseLocation.value
                                        )
                                    )
                                    if (tempsubjects != null) {

                                        subjectDao?.clearSubjects()
                                        subjectDao?.insertSubjects(tempsubjects)
                                        subjects = tempsubjects
                                    }
                                    CDSUR.requestUpdateAll()
                                    withContext(Dispatchers.Main) {
                                        navController.navigate("home")
                                    }
                                }
                            },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 5.dp, end = 30.dp)
                            ) { Text("Add") }

                        }
                    }
                }
            }
        }
        composable("edit_course_dialog/{id}") {
            var db: RoomDatabase? = null
            var subjectDao: MainActivity.Companion.SubjectDao? = null
            var subject: Subject? = null
            if(context != null) {
                db = Room.databaseBuilder(context, AppDatabase::class.java, "Subjects").build()
                subjectDao = db.subjectDao()
                LaunchedEffect(subjects) {
                    CoroutineScope(Dispatchers.IO).launch {
                        subjects = subjectDao.getAllSubjects()
                        for(subjectt in subjects) {
                            if(subjectt.id == it.arguments?.getString("id")!!.toInt()) {
                                subject = subjectt
                                break
                            }
                        }
                        try {
                            if (subject != null && !returningFromTimePicker) {
                                var CourseStartTime = subject!!.startTime
                                var CourseEndTime = subject!!.endTime
                                startTimePickerLabel = CourseStartTime
                                endTimePickerLabel = CourseEndTime
                                pickerStateHourS.scrollToOption(
                                    CourseStartTime.substring(
                                        0,
                                        CourseStartTime.indexOf(":")
                                    ).toInt() - 1
                                )
                                pickerStateMinuteS.scrollToOption(
                                    CourseStartTime.substring(
                                        CourseStartTime.indexOf(":") + 1,
                                        CourseStartTime.indexOf(" ")
                                    ).toInt()
                                )
                                pickerStateAMPMS.scrollToOption(
                                    if (CourseStartTime.substring(
                                            CourseStartTime.indexOf(" ") + 1
                                        ) == "AM"
                                    ) 0 else 1
                                )

                                pickerStateHourE.scrollToOption(
                                    CourseEndTime.substring(
                                        0,
                                        CourseEndTime.indexOf(":")
                                    ).toInt() - 1
                                )
                                pickerStateMinuteE.scrollToOption(
                                    CourseEndTime.substring(
                                        CourseEndTime.indexOf(
                                            ":"
                                        ) + 1, CourseEndTime.indexOf(" ")
                                    ).toInt()
                                )
                                pickerStateAMPME.scrollToOption(
                                    if (CourseEndTime.substring(
                                            CourseEndTime.indexOf(" ") + 1
                                        ) == "AM"
                                    ) 0 else 1
                                )
                                courseName.value = subject!!.name
                                courseLocation.value = subject!!.location

                                Daym.value = subject!!.daym
                                Dayt.value = subject!!.dayt
                                Dayw.value = subject!!.dayw
                                Dayr.value = subject!!.dayr
                                Dayf.value = subject!!.dayf
                                Days.value = subject!!.days
                                Dayu.value = subject!!.dayu
                            }
                        }
                        catch (e: Exception) {

                        }
                    }
                }
            }

            ScreenScaffold(modifier = Modifier.background(MaterialTheme.colors.background)) {
                LazyColumn {
                    item {
                        TextInput(
                            "Course Name",
                            value = courseName.value,
                            onChange = { courseName.value = it }
                        )
//                            BasicTextField(
//                                lineLimits = SingleLine,
////                                label = { Text("Course Name") },
//                                modifier = Modifier.fillMaxWidth().padding(start = 30.dp, end = 30.dp, bottom = 20.dp, top = 20.dp ),
//                                state = courseName
//                            )
                    }
                    item {
                        Row {
                            ToggleButton(checked = Daym.value, onCheckedChange = {Daym.value = !Daym.value}) { Text("M") }
                            ToggleButton(checked = Dayt.value, onCheckedChange = {Dayt.value = !Dayt.value}) { Text("T") }
                            ToggleButton(checked = Dayw.value, onCheckedChange = {Dayw.value = !Dayw.value}) { Text("W") }
                            ToggleButton(checked = Dayr.value, onCheckedChange = {Dayr.value = !Dayr.value}) { Text("R") }
                            ToggleButton(checked = Dayf.value, onCheckedChange = {Dayf.value = !Dayf.value}) { Text("F") }
                            ToggleButton(checked = Days.value, onCheckedChange = {Days.value = !Days.value}) { Text("S") }
                            ToggleButton(checked = Dayu.value, onCheckedChange = {Dayu.value = !Dayu.value}) { Text("U") }
                        }
                    }
                    item {
                        Row {
                            Button(onClick = {
                                navController.navigate("start_time_picker")
                            },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 30.dp, end = 5.dp)
                            ) { Text(text=startTimePickerLabel) }
                            Button(onClick = {
                                navController.navigate("end_time_picker")
                            },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 5.dp, end = 30.dp)
                            ) { Text(text=endTimePickerLabel) }

                        }
                    }
                    item {
                        TextInput(
                            "Location",
                            value = courseLocation.value,
                            onChange = { courseLocation.value = it }
                        )
//                            BasicTextField(
////                                value = courseLocation,
//                                lineLimits = SingleLine,
////                                label = { Text("Location") },
//                                modifier = Modifier.fillMaxWidth().padding(start = 30.dp, end = 30.dp, bottom = 20.dp, top = 20.dp ),
//                                state = courseLocation
//                            )

                    }
                    item {
                        Row(modifier = Modifier.padding(bottom = 30.dp)) {
                            Button(onClick = {
                                navController.navigate("home")
                            },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 30.dp, end = 5.dp)
                            ) { Text("Cancel") }
                            Button(onClick = {
//                                if(subject != null) {
                                    CoroutineScope(Dispatchers.IO).launch {
                                        var tempsubjects = subjectDao?.getAllSubjects()
                                        for(subjectt in tempsubjects!!) {
                                            if(subjectt.id == it.arguments?.getString("id")!!.toInt()) {
                                                subject = subjectt
                                                break
                                            }
                                        }
                                        tempsubjects = tempsubjects?.filterNot { it.id == subject!!.id }
                                        tempsubjects = tempsubjects?.plus(
                                            Subject(
                                                Random.nextInt(10000),
                                                courseName.value,
                                                startTimePickerLabel.toString(),
                                                endTimePickerLabel.toString(),
                                                Daym.value,
                                                Dayt.value,
                                                Dayw.value,
                                                Dayr.value,
                                                Dayf.value,
                                                Days.value,
                                                Dayu.value,
                                                courseLocation.value
                                            )
                                        )
                                        if (tempsubjects != null) {

                                            subjectDao?.clearSubjects()
                                            subjectDao?.insertSubjects(tempsubjects)
                                            subjects = tempsubjects
                                        }
                                        CDSUR.requestUpdateAll()
                                        withContext(Dispatchers.Main) {
                                            navController.navigate("home")
                                        }
                                    }
//                                }
                            },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 5.dp, end = 30.dp)
                            ) { Text("Edit") }

                        }
                    }
                }
            }
        }
        composable("start_time_picker") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colors.background),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                var items = listOf("AM", "PM")
                Spacer(modifier = Modifier.size(30.dp))
                Text(text = if (pickerGroupStateS.selectedIndex == 0) "Hours" else if (pickerGroupStateS.selectedIndex == 1) "Minutes" else "AM/PM")
                Spacer(modifier = Modifier.size(10.dp))
                PickerGroup(
                    PickerGroupItem(
                        pickerState = pickerStateHourS,
                        option = { optionIndex, _ -> Text(text = "%2d".format(optionIndex + 1)) },
                        modifier = Modifier.size(40.dp, 100.dp),
                    ),
                    PickerGroupItem(
                        pickerState = pickerStateMinuteS,
                        option = { optionIndex, _ -> Text(text = "%02d".format(optionIndex)) },
                        modifier = Modifier.size(40.dp, 100.dp),
                    ),
                    PickerGroupItem(
                        pickerState = pickerStateAMPMS,
                        option = { optionIndex, _ -> Text(text = items[optionIndex].toString()) },
                        modifier = Modifier.size(40.dp, 100.dp),
//                contentDescription = pickerStateAMPMContentDescription

                    ),

                    pickerGroupState = pickerGroupStateS,
                    autoCenter = false,
                )
//            TimePicker(pickerGroupStateS, pickerStateHourS, pickerStateMinuteS, pickerStateAMPMS, contentDescriptionAMPMS)
                Row {
                    Button(onClick = {
//                    TODO: Cancel action return to add/edit
                        navController.navigateUp()
                    },
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 40.dp, end = 1.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(onClick = {
                        startTimePickerLabel = "${hours[pickerStateHourS.selectedOption]}:${
                            "%02d".format(pickerStateMinuteS.selectedOption)
                        } ${items[pickerStateAMPMS.selectedOption]}"
                        returningFromTimePicker = true
                        navController.navigateUp()
                    },
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 1.dp, end = 40.dp)
                    ) {
                        Text("Confirm")
                    }

                }
            }
        }
        composable("end_time_picker") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colors.background),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                var items = listOf("AM", "PM")
                Spacer(modifier = Modifier.size(30.dp))
                Text(text = if (pickerGroupStateE.selectedIndex == 0) "Hours" else if(pickerGroupStateE.selectedIndex == 1) "Minutes" else "AM/PM")
                Spacer(modifier = Modifier.size(10.dp))
                PickerGroup(
                    PickerGroupItem(
                        pickerState = pickerStateHourE,
                        option = { optionIndex, _ -> Text(text = "%2d".format(optionIndex+1)) },
                        modifier = Modifier.size(80.dp, 100.dp),
                    ),
                    PickerGroupItem(
                        pickerState = pickerStateMinuteE,
                        option = { optionIndex, _ -> Text(text = "%02d".format(optionIndex)) },
                        modifier = Modifier.size(80.dp, 100.dp),
                    ),
                    PickerGroupItem(
                        pickerState = pickerStateAMPME,
                        option = { optionIndex, _ -> Text(text = items[optionIndex].toString()) },
                        modifier = Modifier.size(80.dp, 100.dp),
//                contentDescription = pickerStateAMPMContentDescription

                    ),

                    pickerGroupState = pickerGroupStateE,
                    autoCenter = false,
                )
                Row {
                    Button(onClick = {
                        navController.navigateUp()
                    },
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 40.dp, end = 1.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(onClick = {
                        endTimePickerLabel = "${hours[pickerStateHourE.selectedOption]}:${"%02d".format(pickerStateMinuteE.selectedOption)} ${items[pickerStateAMPME.selectedOption]}"
                        returningFromTimePicker = true
                        navController.navigateUp()

                    },
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 1.dp, end = 40.dp)
                    ) {
                        Text("Confirm")
                    }

                }
            }
//            TimePicker(pickerGroupStateE, pickerStateHourE, pickerStateMinuteE, pickerStateAMPME, contentDescriptionAMPME)

        }
        composable("subject_options_menu") {
            ScreenScaffold(modifier = Modifier.background(MaterialTheme.colors.background)) {
                LazyColumn {
                    item {
                        Text(selectedSubject!!.name, modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, bottom = 5.dp, top = 30.dp),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                    item {
                        Text(selectedSubject!!.location, modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, bottom = 5.dp, top = 5.dp),
                            textAlign = TextAlign.Center)
                    }
                    item {
                        Text("${selectedSubject!!.startTime} - ${selectedSubject!!.endTime}", modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, bottom = 5.dp, top = 5.dp),
                            textAlign = TextAlign.Center,
                            fontSize = 17.sp)
                    }

                    item {
                        Chip(
                            label = { Text("Edit") },
                            onClick = {
                                navController.navigate("edit_course_dialog/${selectedSubject!!.id}")
                                returningFromTimePicker = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 30.dp, end = 30.dp, bottom = 10.dp, top = 10.dp)
                        )
                    }
                    item {
                        Chip(
                            label = { Text("Delete") },
                            onClick = {
                                subjects = subjects.filterNot { it == selectedSubject }
                                CoroutineScope(Dispatchers.IO).launch {
                                    if (subjects != null) {
                                        subjectDao?.clearSubjects()
                                        subjectDao?.insertSubjects(subjects)
                                    }
                                    CDSUR.requestUpdateAll()
                                }
                                navController.navigateUp()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 30.dp, end = 30.dp, bottom = 10.dp, top = 10.dp)
                        )
                    }

                }
            }
        }
    }
}

@Composable
fun SubjectItem(subject: Subject, onLongPress: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = { onLongPress() }
                )
            },
        content = {
            Column(
                modifier = Modifier
                    .padding(12.dp)
            ) {
                Text(subject.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(2.dp))
                Text("${subject.startTime} - ${subject.endTime}", fontSize = 12.sp, color = Color.LightGray)
                var days: String = (if(subject.daym) "M " else "") + (if(subject.dayt) "T " else "") + (if(subject.dayw) "W " else "") + (if(subject.dayr) "R " else "") + (if(subject.dayf) "F " else "") + (if(subject.days) "S " else "") + (if(subject.dayu) "U" else "")
                Text("${days}", fontSize = 12.sp, color = Color.LightGray)
                Text(subject.location, fontSize = 12.sp, color = Color.LightGray)
            }
        },
        onClick = {onLongPress()},
    )
}
@Composable
fun WearApp(greetingName: String) {
    ScheduleVIewerTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background),
            contentAlignment = Alignment.Center
        ) {
            TimeText()
            Greeting(greetingName = greetingName)
        }
    }
}

@Composable
fun Greeting(greetingName: String) {
    Text(
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        color = MaterialTheme.colors.primary,
        text = stringResource(R.string.hello_world, greetingName)
    )
}


@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun DefaultPreview() {
    ScreenScaffold(modifier = Modifier.background(MaterialTheme.colors.background)) {
        LazyColumn(horizontalAlignment = Alignment.CenterHorizontally) {
            item {
                Text("GCIS123", modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 5.dp, top = 5.dp),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
            item {
                Text("E217", modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 5.dp, top = 5.dp),
                    textAlign = TextAlign.Center)
            }
            item {
                Chip(
                    label = { Text("Edit") },
                    onClick = {
//                        navController.navigate("edit_course_dialog/${selectedSubject!!.id}")
//                        returningFromTimePicker = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 30.dp, end = 30.dp, bottom = 10.dp, top = 10.dp)
                )
            }
            item {
                Chip(
                    label = { Text("Delete") },
                    onClick = {
//                        subjects = subjects.filterNot { it == selectedSubject }
//                        CoroutineScope(Dispatchers.IO).launch {
//                            if (subjects != null) {
//                                subjectDao?.clearSubjects()
//                                subjectDao?.insertSubjects(subjects)
//                            }
//                            CDSUR.requestUpdateAll()
//                        }
//                        navController.navigateUp()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 30.dp, end = 30.dp, bottom = 10.dp, top = 10.dp)
                )
            }

        }
    }
}
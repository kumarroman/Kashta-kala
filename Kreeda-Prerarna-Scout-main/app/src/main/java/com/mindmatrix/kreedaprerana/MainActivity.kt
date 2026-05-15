package com.mindmatrix.kreedaprerana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindmatrix.kreedaprerana.data.AthleteEntity
import com.mindmatrix.kreedaprerana.data.AthleticEvent
import com.mindmatrix.kreedaprerana.data.BadgeLevel
import com.mindmatrix.kreedaprerana.data.LeaderboardRow
import com.mindmatrix.kreedaprerana.data.TrialEntity
import com.mindmatrix.kreedaprerana.domain.BenchmarkConfig
import com.mindmatrix.kreedaprerana.ui.KreedaViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: KreedaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KreedaTheme {
                KreedaApp(viewModel)
            }
        }
    }
}

private enum class Screen(val label: String, val icon: ImageVector) {
    Athletes("Athletes", Icons.Default.Person),
    Logger("Logger", Icons.Default.Timer),
    Batch("Batch", Icons.Default.Groups),
    Board("Board", Icons.Default.EmojiEvents),
    Curve("Curve", Icons.Default.Analytics)
}

@Composable
private fun KreedaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = Color(0xFF126A57),
            secondary = Color(0xFFB2492E),
            tertiary = Color(0xFF2F65A7),
            surface = Color(0xFFF8FAF7),
            background = Color(0xFFF3F6F1)
        ),
        content = content
    )
}

@Composable
private fun KreedaApp(viewModel: KreedaViewModel) {
    var screen by remember { mutableStateOf(Screen.Athletes) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val message by viewModel.message.collectAsState()

    LaunchedEffect(message) {
        message?.let { scope.launch { snackbar.showSnackbar(it.text) } }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            Column(Modifier.background(MaterialTheme.colorScheme.surface)) {
                Text(
                    "Kreeda-Prerana Scout",
                    modifier = Modifier.padding(start = 16.dp, top = 18.dp, bottom = 8.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                TabRow(selectedTabIndex = screen.ordinal) {
                    Screen.entries.forEach { item ->
                        Tab(
                            selected = screen == item,
                            onClick = { screen = item },
                            icon = { Icon(item.icon, item.label) },
                            text = { Text(item.label, maxLines = 1) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            color = MaterialTheme.colorScheme.background
        ) {
            when (screen) {
                Screen.Athletes -> AthleteScreen(viewModel)
                Screen.Logger -> LoggerScreen(viewModel)
                Screen.Batch -> BatchScreen(viewModel)
                Screen.Board -> LeaderboardScreen(viewModel)
                Screen.Curve -> CurveScreen(viewModel)
            }
        }
    }
}

@Composable
private fun AthleteScreen(viewModel: KreedaViewModel) {
    val athletes by viewModel.athletes.collectAsState()
    val selectedId by viewModel.selectedAthleteId.collectAsState()
    var editId by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var classSection by remember { mutableStateOf("") }
    var sports by remember { mutableStateOf("Athletics") }

    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (editId == null) "Create Athlete Profile" else "Edit Athlete Profile", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(age, { age = it.filter(Char::isDigit) }, label = { Text("Age") }, modifier = Modifier.width(96.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(classSection, { classSection = it }, label = { Text("Class") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(sports, { sports = it }, label = { Text("Sports") }, modifier = Modifier.weight(1f))
                }
                Button(
                    onClick = {
                        viewModel.saveAthlete(editId, name, age, classSection, sports)
                        editId = null
                        name = ""
                        age = ""
                        classSection = ""
                        sports = "Athletics"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Save Profile")
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(athletes, key = { it.athleteId }) { athlete ->
                AthleteCard(
                    athlete = athlete,
                    selected = athlete.athleteId == selectedId,
                    onSelect = { viewModel.selectAthlete(athlete.athleteId) },
                    onEdit = {
                        editId = athlete.athleteId
                        name = athlete.name
                        age = athlete.age.toString()
                        classSection = athlete.classSection
                        sports = athlete.sports
                    },
                    onDelete = { viewModel.deleteAthlete(athlete.athleteId) }
                )
            }
        }
    }
}

@Composable
private fun AthleteCard(
    athlete: AthleteEntity,
    selected: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onSelect,
        colors = CardDefaults.cardColors(containerColor = if (selected) Color(0xFFE0F1EC) else Color.White)
    ) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(athlete.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(athlete.name, fontWeight = FontWeight.Bold)
                Text("Age ${athlete.age} | ${athlete.classSection} | ${athlete.sports}", style = MaterialTheme.typography.bodyMedium)
            }
            OutlinedButton(onClick = onEdit) { Text("Edit") }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Delete athlete") }
        }
    }
}

@Composable
private fun LoggerScreen(viewModel: KreedaViewModel) {
    val athletes by viewModel.athletes.collectAsState()
    val selectedId by viewModel.selectedAthleteId.collectAsState()
    val selectedEvent by viewModel.selectedEvent.collectAsState()
    val timer by viewModel.timerState.collectAsState()
    var distance by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PickerRow(athletes, selectedId, selectedEvent, viewModel::selectAthlete) { viewModel.selectedEvent.value = it }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("%.2f".format(timer.elapsedSeconds), fontSize = 56.sp, fontWeight = FontWeight.Bold)
                Text("seconds", color = Color.Gray)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ElevatedButton(onClick = viewModel::startTimer, modifier = Modifier.weight(1f).height(58.dp)) {
                        Icon(Icons.Default.PlayArrow, null)
                        Text("Start")
                    }
                    ElevatedButton(onClick = viewModel::stopTimer, modifier = Modifier.weight(1f).height(58.dp)) {
                        Icon(Icons.Default.Stop, null)
                        Text("Stop")
                    }
                    OutlinedButton(onClick = viewModel::lapTimer, modifier = Modifier.weight(1f).height(58.dp)) {
                        Text("Lap")
                    }
                    OutlinedButton(onClick = viewModel::resetTimer, modifier = Modifier.weight(1f).height(58.dp)) {
                        Icon(Icons.Default.Refresh, null)
                        Text("Reset")
                    }
                }
                Button(onClick = viewModel::saveTimedTrial, Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Icon(Icons.Default.Save, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Save Timed Trial")
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Distance Logger", fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = distance,
                    onValueChange = { distance = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Result in ${selectedEvent.unit}") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(onClick = { viewModel.saveDistanceTrial(distance); distance = "" }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Add, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Save Distance Trial")
                }
            }
        }
    }
}

@Composable
private fun BatchScreen(viewModel: KreedaViewModel) {
    val athletes by viewModel.athletes.collectAsState()
    val selectedEvent by viewModel.selectedEvent.collectAsState()
    val results = remember { mutableStateMapOf<String, String>() }

    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EventDropdown(selectedEvent) { viewModel.selectedEvent.value = it }
        Button(
            onClick = {
                viewModel.saveBatch(results)
                results.clear()
            },
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) {
            Icon(Icons.Default.Save, null)
            Spacer(Modifier.width(8.dp))
            Text("Save Batch Session")
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(athletes.take(30), key = { it.athleteId }) { athlete ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(athlete.name, fontWeight = FontWeight.Bold)
                            Text("${athlete.classSection} | ${athlete.sports}")
                        }
                        OutlinedTextField(
                            value = results[athlete.athleteId].orEmpty(),
                            onValueChange = { results[athlete.athleteId] = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text(selectedEvent.unit) },
                            modifier = Modifier.width(120.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardScreen(viewModel: KreedaViewModel) {
    val rows by viewModel.leaderboard.collectAsState()
    val selectedEvent by viewModel.selectedEvent.collectAsState()
    val classFilter by viewModel.classFilter.collectAsState()
    val sportFilter by viewModel.sportFilter.collectAsState()

    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EventDropdown(selectedEvent) { viewModel.selectedEvent.value = it }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = classFilter,
                onValueChange = { viewModel.classFilter.value = it.ifBlank { "All" } },
                label = { Text("Class filter") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = sportFilter,
                onValueChange = { viewModel.sportFilter.value = it.ifBlank { "All" } },
                label = { Text("Sport filter") },
                modifier = Modifier.weight(1f)
            )
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(rows.take(50)) { row ->
                LeaderboardCard(row, rows.indexOf(row) + 1)
            }
        }
    }
}

@Composable
private fun LeaderboardCard(row: LeaderboardRow, rank: Int) {
    val medal = when (rank) {
        1 -> Color(0xFFFFD54F)
        2 -> Color(0xFFB0BEC5)
        3 -> Color(0xFFD39B6A)
        else -> Color.White
    }
    Card(colors = CardDefaults.cardColors(containerColor = medal)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("#$rank", fontWeight = FontWeight.Bold, modifier = Modifier.width(52.dp))
            Column(Modifier.weight(1f)) {
                Text(row.name, fontWeight = FontWeight.Bold)
                Text("${row.classSection} | Age ${row.age} | ${row.event.label}")
            }
            Text("%.2f ${row.unit}".format(row.value), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CurveScreen(viewModel: KreedaViewModel) {
    val athletes by viewModel.athletes.collectAsState()
    val selectedId by viewModel.selectedAthleteId.collectAsState()
    val selectedEvent by viewModel.selectedEvent.collectAsState()
    val trials by viewModel.selectedEventTrials.collectAsState()
    val badges by viewModel.selectedBadges.collectAsState()
    val trend by viewModel.trend.collectAsState()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PickerRow(athletes, selectedId, selectedEvent, viewModel::selectAthlete) { viewModel.selectedEvent.value = it }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Talent Curve", fontWeight = FontWeight.Bold)
                Text("Trend: $trend")
                TalentCurveChart(trials, BenchmarkConfig.threshold(selectedEvent, BadgeLevel.District), selectedEvent)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Earned Badges", fontWeight = FontWeight.Bold)
                if (badges.isEmpty()) Text("No badges yet")
                badges.forEach { Text("${it.badgeLevel.label} - ${it.event.label}") }
            }
        }
    }
}

@Composable
private fun TalentCurveChart(trials: List<TrialEntity>, benchmark: Double, event: AthleticEvent) {
    val lineColor = MaterialTheme.colorScheme.tertiary
    val benchColor = MaterialTheme.colorScheme.secondary
    Canvas(Modifier.fillMaxWidth().height(240.dp).background(Color(0xFFF7F8F5))) {
        val values = (trials.map { it.performanceValue } + benchmark).ifEmpty { listOf(0.0, 1.0) }
        val min = values.minOrNull() ?: 0.0
        val max = values.maxOrNull() ?: 1.0
        val spread = (max - min).takeIf { it > 0.0 } ?: 1.0
        fun y(value: Double): Float = size.height - (((value - min) / spread).toFloat() * size.height)
        val xStep = if (trials.size <= 1) size.width else size.width / (trials.size - 1)

        drawLine(Color.LightGray, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 2f)
        drawLine(Color.LightGray, Offset(0f, 0f), Offset(0f, size.height), strokeWidth = 2f)
        drawLine(
            benchColor,
            Offset(0f, y(benchmark)),
            Offset(size.width, y(benchmark)),
            strokeWidth = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f))
        )
        if (trials.size > 1) {
            trials.zipWithNext().forEachIndexed { index, pair ->
                drawLine(
                    lineColor,
                    Offset(index * xStep, y(pair.first.performanceValue)),
                    Offset((index + 1) * xStep, y(pair.second.performanceValue)),
                    strokeWidth = 5f,
                    cap = StrokeCap.Round
                )
            }
        }
        trials.forEachIndexed { index, trial ->
            drawCircle(lineColor, radius = 8f, center = Offset(index * xStep, y(trial.performanceValue)))
        }
        if (trials.isEmpty()) {
            drawCircle(lineColor.copy(alpha = 0.25f), radius = 60f, center = center, style = Stroke(width = 4f))
        }
    }
    Text("District benchmark: %.2f ${event.unit}".format(benchmark), color = MaterialTheme.colorScheme.secondary)
}

@Composable
private fun PickerRow(
    athletes: List<AthleteEntity>,
    selectedId: String?,
    selectedEvent: AthleticEvent,
    onAthlete: (String) -> Unit,
    onEvent: (AthleticEvent) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AthleteDropdown(athletes, selectedId, onAthlete, Modifier.weight(1f))
        EventDropdown(selectedEvent, Modifier.weight(1f), onEvent)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AthleteDropdown(
    athletes: List<AthleteEntity>,
    selectedId: String?,
    onAthlete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = athletes.firstOrNull { it.athleteId == selectedId }?.name ?: "Select athlete"
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text("Athlete") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            athletes.forEach {
                DropdownMenuItem(text = { Text(it.name) }, onClick = { onAthlete(it.athleteId); expanded = false })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventDropdown(
    selectedEvent: AthleticEvent,
    modifier: Modifier = Modifier,
    onEvent: (AthleticEvent) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier) {
        OutlinedTextField(
            value = selectedEvent.label,
            onValueChange = {},
            readOnly = true,
            label = { Text("Event") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            AthleticEvent.entries.forEach {
                DropdownMenuItem(text = { Text("${it.label} (${it.unit})") }, onClick = { onEvent(it); expanded = false })
            }
        }
    }
}

package com.senac.ex01_layout

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.senac.ex01_layout.model.Priority
import com.senac.ex01_layout.model.Status
import com.senac.ex01_layout.ui.theme.Ex01LayoutTheme
import com.senac.ex01_layout.viewmodel.TaskViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Ex01LayoutTheme {
                Layout01()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Layout01() {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = { UILabBottomBar() },
        topBar = { UILabTopBar() }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Fields()
        }
    }
}

@Composable
private fun Fields() {

    val viewModel: TaskViewModel = viewModel()
    val state = viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val dateTime = state.value.dateTime

    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    Column {

        // Título
        Text(text = stringResource(R.string.title))

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = state.value.title,
            onValueChange = { viewModel.updateTitle(it) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(text = stringResource(R.string.time_and_date))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "📅 ${dateTime.format(dateFormatter)}",
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = "⏰ ${dateTime.format(timeFormatter)}",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        // Status
        Text(text = stringResource(R.string.status))

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = state.value.status == Status.Done,
                onClick = { viewModel.updateStatus(Status.Done) }
            )
            Text(text = stringResource(R.string.done))

            RadioButton(
                selected = state.value.status == Status.NotDone,
                onClick = { viewModel.updateStatus(Status.NotDone) }
            )
            Text(text = stringResource(R.string.not_done))
        }

        // Prioridade
        Text(text = "Priority")

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = state.value.priority == Priority.Low,
                onClick = { viewModel.updatePriority(Priority.Low) }
            )
            Text(text = stringResource(R.string.low))

            RadioButton(
                selected = state.value.priority == Priority.Medium,
                onClick = { viewModel.updatePriority(Priority.Medium) }
            )
            Text(text = stringResource(R.string.medium))

            RadioButton(
                selected = state.value.priority == Priority.High,
                onClick = { viewModel.updatePriority(Priority.High) }
            )
            Text(text = stringResource(R.string.high))
        }
        // Botões
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Button(onClick = {
                showDatePicker(
                    context = context,
                    initialDate = dateTime.toLocalDate(),
                    onDateSelected = { viewModel.updateDate(it) }
                )
            }) {
                Text(text = stringResource(R.string.choose_date))
            }

            Button(onClick = {
                showTimePicker(
                    context = context,
                    initialTime = dateTime.toLocalTime(),
                    onTimeSelected = { viewModel.updateTime(it) }
                )
            }) {
                Text(text = stringResource(R.string.choose_time))
            }
        }
    }
}

@Composable
fun UILabBottomBar() {
    val viewModel: TaskViewModel = viewModel()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Button(onClick = { /* cancelar */ }) {
            Text(text = stringResource(R.string.cancel))
        }

        Button(onClick = { viewModel.reset() }) {
            Text(text = stringResource(R.string.reset))
        }

        Button(onClick = { viewModel.submit() }) {
            Text(text = stringResource(R.string.submit))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UILabTopBar() {
    TopAppBar(
        title = {
            Text(text = stringResource(R.string.app_title))
        }
    )
}

// =========================
// 📅 DATE PICKER
// =========================
fun showDatePicker(
    context: Context,
    initialDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {
    DatePickerDialog(
        context,
        { _, year, month, day ->
            onDateSelected(LocalDate.of(year, month + 1, day))
        },
        initialDate.year,
        initialDate.monthValue - 1,
        initialDate.dayOfMonth
    ).show()
}

// =========================
// ⏰ TIME PICKER
// =========================
fun showTimePicker(
    context: Context,
    initialTime: LocalTime,
    onTimeSelected: (LocalTime) -> Unit
) {
    TimePickerDialog(
        context,
        { _, hour, minute ->
            onTimeSelected(LocalTime.of(hour, minute))
        },
        initialTime.hour,
        initialTime.minute,
        true
    ).show()
}

@Preview(showBackground = true)
@Composable
fun LayoutPreview() {
    Ex01LayoutTheme {
        Layout01()
    }
}
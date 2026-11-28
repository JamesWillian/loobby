package app.loobby.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.flow.drop
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime

/**
 * Calendário aberto na própria tela, a partir de hoje. Escolher um dia entrega
 * a data e fecha o painel. O calendário do Material usa meia-noite em UTC; aqui
 * ela volta a ser uma data de calendário, sem fuso.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerPanel(
    dateDigits: String,
    onPicked: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }
    val state = rememberDatePickerState(
        initialSelectedDateMillis = parseDateDigits(dateDigits)
            ?.atStartOfDayIn(TimeZone.UTC)?.toEpochMilliseconds(),
        selectableDates = remember(today) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcMillisToDate(utcTimeMillis) >= today

                override fun isSelectableYear(year: Int): Boolean = year >= today.year
            }
        },
    )
    LaunchedEffect(state) {
        snapshotFlow { state.selectedDateMillis }.drop(1).collect { millis ->
            millis?.let { onPicked(utcMillisToDate(it)) }
        }
    }
    DatePicker(state = state, showModeToggle = false, modifier = modifier.fillMaxWidth())
}

/**
 * Relógio aberto na própria tela, em 24 horas. Cada ajuste já entrega HHMM; sem hora
 * escolhida ainda, parte da hora atual.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerPanel(
    timeDigits: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val initial = remember {
        parseTimeDigits(timeDigits)
            ?: Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).let { it.hour to it.minute }
    }
    val state = rememberTimePickerState(initialHour = initial.first, initialMinute = initial.second, is24Hour = true)
    LaunchedEffect(state) {
        snapshotFlow { state.hour to state.minute }.collect { (hour, minute) ->
            onChange(hour.toString().padStart(2, '0') + minute.toString().padStart(2, '0'))
        }
    }
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        TimePicker(state = state)
    }
}

private fun utcMillisToDate(millis: Long): LocalDate =
    Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date

/** HHMM → (hora, minuto), ou null se incompleto ou inválido. */
private fun parseTimeDigits(digits: String): Pair<Int, Int>? {
    if (digits.length != 4) return null
    val hour = digits.substring(0, 2).toInt()
    val minute = digits.substring(2, 4).toInt()
    return if (hour in 0..23 && minute in 0..59) hour to minute else null
}

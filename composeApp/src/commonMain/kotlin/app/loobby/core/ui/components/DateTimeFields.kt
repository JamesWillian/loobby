package app.loobby.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.loobby.theme.Spacing
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.number

private enum class OpenPicker { Date, Time }

/**
 * Data e hora em dois cards lado a lado. Tocar em um abre, logo abaixo, o calendário
 * ou o relógio, sem digitar. Os dois valores seguem guardados só como dígitos
 * (DDMMAAAA e HHMM), o formato que o formulário usa.
 */
@Composable
fun DateTimeFields(
    dateDigits: String,
    timeDigits: String,
    onDateChange: (String) -> Unit,
    onTimeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf<OpenPicker?>(null) }
    fun toggle(picker: OpenPicker) { open = if (open == picker) null else picker }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            DateTimeSelectorCard(
                label = "Data *",
                value = parseDateDigits(dateDigits)?.toDisplay().orEmpty(),
                placeholder = "Escolher",
                icon = Icons.Outlined.CalendarMonth,
                expanded = open == OpenPicker.Date,
                onClick = { toggle(OpenPicker.Date) },
                modifier = Modifier.weight(1.2f),
            )
            DateTimeSelectorCard(
                label = "Hora *",
                value = timeDigits.takeIf { it.length == 4 }?.let { "${it.take(2)}:${it.drop(2)}" }.orEmpty(),
                placeholder = "Escolher",
                icon = Icons.Outlined.Schedule,
                expanded = open == OpenPicker.Time,
                onClick = { toggle(OpenPicker.Time) },
                modifier = Modifier.weight(0.8f),
            )
        }
        AnimatedVisibility(visible = open == OpenPicker.Date) {
            DatePickerPanel(
                dateDigits = dateDigits,
                onPicked = { onDateChange(it.toDigits()); open = null },
            )
        }
        AnimatedVisibility(visible = open == OpenPicker.Time) {
            TimePickerPanel(timeDigits = timeDigits, onChange = onTimeChange)
        }
    }
}

/** "28 nov 2026". */
private fun LocalDate.toDisplay(): String = "$day ${month.shortName()} $year"

private fun Month.shortName(): String =
    listOf("jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez")[number - 1]

/** DDMMAAAA → data, ou null se incompleta ou inválida. */
fun parseDateDigits(digits: String): LocalDate? {
    if (digits.length != 8) return null
    return runCatching {
        LocalDate(
            year = digits.substring(4, 8).toInt(),
            month = digits.substring(2, 4).toInt(),
            day = digits.substring(0, 2).toInt(),
        )
    }.getOrNull()
}

/** Data → DDMMAAAA, o formato que os campos guardam. */
fun LocalDate.toDigits(): String =
    day.toString().padStart(2, '0') + month.number.toString().padStart(2, '0') + year.toString()

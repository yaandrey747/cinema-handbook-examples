package ru.adev.cinema.handbook.components

import androidx.compose.foundation.layout.width
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cinemahandbook.core.resources.generated.resources.Res
import cinemahandbook.core.resources.generated.resources.cancel
import cinemahandbook.core.resources.generated.resources.save
import org.jetbrains.compose.resources.stringResource
import ru.adev.cinema.handbook.theme.AppTheme

@ExperimentalMaterial3Api
@Composable
fun AppDatePickerDialog(
    datePickerState: DatePickerState,
    onDateChanged: (Long) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val colors = AppTheme.colors

    DatePickerDialog(
        onDismissRequest = { onDismissRequest() },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismissRequest()
                    datePickerState.selectedDateMillis?.let {
                        onDateChanged(it)
                    }
                }
            ) {
                Text(
                    text = stringResource(Res.string.save),
                    textAlign = TextAlign.Center,
                    color = colors.accent.accent100,
                    style = AppTheme.typography.bodySRegular14
                )
            }
        },
        modifier = Modifier
            .width(300.dp),
        dismissButton = {
            TextButton(onClick = { onDismissRequest() }) {
                Text(
                    text = stringResource(Res.string.cancel),
                    textAlign = TextAlign.Center,
                    color = colors.accent.accent100,
                    style = AppTheme.typography.bodySRegular14
                )
            }
        },
        shape = DatePickerDefaults.shape,
    ) {
        DatePicker(
            state = datePickerState,
            dateFormatter = DatePickerDefaults.dateFormatter(),
            colors = DatePickerDefaults.colors(
                selectedDayContentColor = colors.neutral.light100,
                selectedDayContainerColor = colors.accent.accent100,
                dayContentColor = colors.neutral.dark100,
                todayContentColor = colors.accent.accent100,
                todayDateBorderColor = colors.accent.accent100,
                subheadContentColor = colors.accent.accent100,
                weekdayContentColor = colors.neutral.dark100,
                yearContentColor = colors.neutral.dark100,
                currentYearContentColor = colors.accent.accent100,
                selectedYearContainerColor = colors.accent.accent100,
                selectedYearContentColor = colors.neutral.light100
            ),
            showModeToggle = false
        )
    }
}
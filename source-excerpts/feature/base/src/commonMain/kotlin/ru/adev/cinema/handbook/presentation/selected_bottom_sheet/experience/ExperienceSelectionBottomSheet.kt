package ru.adev.cinema.handbook.presentation.selected_bottom_sheet.experience

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import ru.adev.cinema.handbook.components.bottom_sheet.AppBottomSheet
import ru.adev.cinema.handbook.components.bottom_sheet.AppBottomSheetState
import ru.adev.cinema.handbook.common.models.Experience
import ru.adev.cinema.handbook.common.models.SelectedValue
import ru.adev.cinema.handbook.presentation.selected_bottom_sheet.SelectionItemView

class ExperienceSheetState() : AppBottomSheetState() {
    private var index: Int = 0

    fun getIndex() = index
    fun setIndex(index: Int) {
        this.index = index
    }
}

@Composable
fun rememberExperienceSheetState(): ExperienceSheetState {
    return remember { ExperienceSheetState() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExperienceSelectionBottomSheet(
    sheetState: ExperienceSheetState,
    onDismiss: (result: Experience?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedValue by remember { mutableStateOf<Experience?>(null) }

    AppBottomSheet(
        appSheetState = sheetState,
        onDismissRequest = {
            onDismiss(selectedValue)
            sheetState.hide()
        },
        modifier = modifier
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                bottom = 50.dp
            ),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            itemsIndexed(Experience.entries.filter { it != Experience.Empty }) { index, data ->
                SelectionItemView(
                    item = object : SelectedValue {
                        override val id: String = index.toString()
                        override val name: String = stringResource(data.resName)
                        override var selected: Boolean = data == selectedValue
                    },
                    onClickItem = { item ->
                        selectedValue =
                            Experience.entries.filter { it != Experience.Empty }[item.id.toInt()]
                        onDismiss(selectedValue)
                        sheetState.hide()
                    },
                )
            }
        }
    }
}

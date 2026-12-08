package home.babbakappa.labflow.appui

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import home.babbakappa.labflow.database.database.DONE
import home.babbakappa.labflow.database.database.NOT_ACTIVE
import home.babbakappa.labflow.database.database.NOT_DONE
import home.babbakappa.labflow.database.database.NO_PASS
import home.babbakappa.labflow.database.database.TaskEntity
import home.babbakappa.labflow.tools.verifyToPlaceStepInUI
import home.babbakappa.labflow.tools.whatToShowInGrade
import home.babbakappa.labflow.tools.whatToShowInResult
import home.babbakappa.labflow.tools.whatToShowInStep
import home.babbakappa.labflow.ui.theme.AppTheme

@Composable
fun SubjectScreen(
    currentTasks: List<TaskEntity>,
    subjectName: String,
    onClickBack: () -> Unit,
    onChangedStatus: (Int, Int, Long) -> Unit,
    onChangedNumber: (String, Long) -> Unit,
    onChangedDescription: (String, Long) -> Unit,
    onChangedGrade: (Int, Long) -> Unit,
    doneCount: Int,
    onChangedResult: (Boolean, Long) -> Unit,
    currentHeaders: List<String>,
    onChangeHeaders: (List<String>) -> Unit,
    onDeleteOneLab: (Long) -> Unit,
    onAddNewLab: (TaskEntity) -> Unit
) {

    val scrollStateHorizontal = rememberScrollState()
    val percentage by remember(doneCount, currentTasks.size) {
        derivedStateOf {
            if (currentTasks.isEmpty()) {
                0 // Если задач нет — 0%
            } else {
                // Умножаем на 100 и округляем до целого числа
                ((doneCount.toFloat() / currentTasks.size) * 100).toInt()
            }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize(),
        color = AppTheme.colors.background
    ) {
        Column(
            modifier = Modifier.systemBarsPadding()
        ) {

            DefaultScreenHead(
                subjectName,
                onClickBack,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.9f)
                    .horizontalScroll(scrollStateHorizontal)
                    .padding(horizontal = 16.dp)
                    .weight(1f)
            ) {
                Column(modifier = Modifier.fillMaxHeight()) {
                    // Шапка таблицы
                    currentTasks.firstOrNull()?.let { firstTask ->
                        ThingAboveOneLine(
                            task = firstTask,
                            currentHeaders = currentHeaders,
                            onChangedHeaders = { newList -> onChangeHeaders(newList) }
                        )
                    }

                    // Отступ между шапкой и контентом таблицы
                    Box(modifier = Modifier.height(8.dp))

                    // Строки таблицы
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(currentTasks) { task ->
                            OneLine(
                                task,
                                onChangedStatus = onChangedStatus,
                                onChangedNumber = onChangedNumber,
                                onChangedDescription = onChangedDescription,
                                onChangedGrade = onChangedGrade,
                                onChangedResult = onChangedResult,
                                onDeleteOneLab = {
                                        id -> onDeleteOneLab(id)
                                },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }

                }
            }

            ThingUnderTheTable(
                percentage,
                onAddNewLab = {
                    val formedLab = TaskEntity(
                        subjectName = currentTasks.first().subjectName,
                        labNumber = "",
                        labTopic = "",
                        status1 = if (currentTasks.first().status1 == DONE) NOT_DONE else currentTasks.first().status1,
                        status2 = if (currentTasks.first().status2 == DONE) NOT_DONE else currentTasks.first().status2,
                        status3 = if (currentTasks.first().status3 == DONE) NOT_DONE else currentTasks.first().status3,
                        status4 = if (currentTasks.first().status4 == DONE) NOT_DONE else currentTasks.first().status4,
                        grade = NO_PASS,
                        done = false
                    )
                    onAddNewLab(formedLab)
                }
            )

        }

    }

}

@Composable
fun ThingUnderTheTable(
    percentage: Int,
    onAddNewLab: () -> Unit
) {

    Box(
        modifier = Modifier
            .height((56 + 56).dp)
            .fillMaxWidth()
            .background(AppTheme.colors.background)
    ) {

        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Сделано: $percentage%",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppTheme.colors.textPrimary
            )

            Button(
                onClick = onAddNewLab,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTheme.colors.primary,
                    contentColor = AppTheme.colors.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
            }
        }

    }


}

@Composable
fun ThingAboveOneLine(
    task: TaskEntity,
    currentHeaders: List<String>,
    onChangedHeaders: (List<String>) -> Unit,
) {

    val headers by remember(currentHeaders) {
        derivedStateOf {
            val list = currentHeaders.toMutableList()
            while (list.size < 4) {
                list.add("Шаг ${list.size + 1}")
            }
            list
        }
    }
    var firstDialogIsOpen by remember { mutableStateOf(false) }
    var secondDialogIsOpen by remember { mutableStateOf(false) }
    var thirdDialogIsOpen by remember { mutableStateOf(false) }
    var fourthDialogIsOpen by remember { mutableStateOf(false) }

    Row(
        // Используем точно такой же шаг Arrangement, как и в функции OneLine!
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Каждому элементу шапки задаем модификатор .width() равный ширине бокса под ним
        Box(
            modifier = Modifier
                .width(DEFAULT_BOX_WIDTH)
                .background(
                    color = AppTheme.colors.primary,
                    shape = RoundedCornerShape(CORNER_DEGREE)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "№",
                fontWeight = FontWeight.Bold,
                color = AppTheme.colors.onPrimary
            )
        }
        Box(
            modifier = Modifier
                .background(
                    color = AppTheme.colors.primary,
                    shape = RoundedCornerShape(CORNER_DEGREE)
                )
                .width(DESCRIPTION_BOX_WIDTH),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Тема",
                fontWeight = FontWeight.Bold,
                color = AppTheme.colors.onPrimary
            )
        }
        if (task.status2 != NOT_ACTIVE) {
            Box(
                modifier = Modifier
                    .width(DEFAULT_BOX_WIDTH)
                    .background(
                        color = AppTheme.colors.primary,
                        shape = RoundedCornerShape(CORNER_DEGREE)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = headers[0],
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { firstDialogIsOpen = true },
                    color = AppTheme.colors.onPrimary
                )
            }
        }
        if (task.status2 != NOT_ACTIVE) {
            Box(
                modifier = Modifier
                    .width(DEFAULT_BOX_WIDTH)
                    .background(
                        color = AppTheme.colors.primary,
                        shape = RoundedCornerShape(CORNER_DEGREE)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = headers[1],
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { secondDialogIsOpen = true },
                    color = AppTheme.colors.onPrimary
                )
            }
        }
        if (task.status3 != NOT_ACTIVE) {
            Box(
                modifier = Modifier
                    .width(DEFAULT_BOX_WIDTH)
                    .background(
                        color = AppTheme.colors.primary,
                        shape = RoundedCornerShape(CORNER_DEGREE)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = headers[2],
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { thirdDialogIsOpen = true },
                    color = AppTheme.colors.onPrimary
                )
            }
        }
        if (task.status4 != NOT_ACTIVE)  {
            Box(
                modifier = Modifier
                    .width(DEFAULT_BOX_WIDTH)
                    .background(
                        color = AppTheme.colors.primary,
                        shape = RoundedCornerShape(CORNER_DEGREE)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = headers[3],
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { fourthDialogIsOpen = true },
                    color = AppTheme.colors.onPrimary
                )
            }
        }
        Box(
            modifier = Modifier
                .width(RESULT_BOX_WIDTH)
                .background(
                    color = AppTheme.colors.primary,
                    shape = RoundedCornerShape(CORNER_DEGREE)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Результат",
                fontWeight = FontWeight.Bold,
                color = AppTheme.colors.onPrimary
            )
        }
    }
    if (firstDialogIsOpen) {
        DefaultDialogWindow(
            "Первый шаг",
            "Название",
            headers[0],
            onCloseDialog = {firstDialogIsOpen = false},
            onChangedData = {
                    newValue -> headers[0] = newValue
                onChangedHeaders(headers.toList())
                firstDialogIsOpen = false
            }
        )
    }
    if (secondDialogIsOpen) {
        DefaultDialogWindow(
            "Второй шаг",
            "Название",
            headers[1],
            onCloseDialog = {secondDialogIsOpen = false},
            onChangedData = {
                    newValue -> headers[1] = newValue
                onChangedHeaders(headers.toList())
                secondDialogIsOpen = false
            }
        )
    }
    if (thirdDialogIsOpen) {
        DefaultDialogWindow(
            "Третий шаг",
            "Название",
            headers[2],
            onCloseDialog = {thirdDialogIsOpen = false},
            onChangedData = {
                    newValue -> headers[2] = newValue
                onChangedHeaders(headers.toList())
                thirdDialogIsOpen = false
            }
        )
    }
    if (fourthDialogIsOpen) {
        DefaultDialogWindow(
            "Четвертый шаг",
            "Название",
            headers[3],
            onCloseDialog = {fourthDialogIsOpen = false},
            onChangedData = {
                    newValue -> headers[3] = newValue
                onChangedHeaders(headers.toList())
                fourthDialogIsOpen = false
            }
        )
    }
}
@Composable
fun OneLine(
    task: TaskEntity,
    onChangedStatus: (Int, Int, Long) -> Unit,
    onChangedNumber: (String, Long) -> Unit,
    onChangedDescription: (String, Long) -> Unit,
    onChangedGrade: (Int, Long) -> Unit,
    onChangedResult: (Boolean, Long) -> Unit,
    onDeleteOneLab: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var confirmDialogActive by remember { mutableStateOf(false) }
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
    ) {
        BoxLabNumber(
            task.labNumber,
            onChangedNumber = {
                    newValue -> onChangedNumber(newValue, task.id)
            }
        )
        BoxLabDescription(
            task.labTopic,
            onChangedDescription = { newValue -> onChangedDescription(newValue, task.id) }
        )
        if (task.status2 != NOT_ACTIVE) {
            StepsStatuses(
                task.status1,
                task.status2,
                task.status3,
                task.status4,
                onStatusChange = { num, st -> onChangedStatus(num, st, task.id) }
            )
        }
        ResultBox(
            task.done,
            onValueChange = {newValue -> onChangedResult(newValue, task.id)}
        )
        Button(
            onClick = {
                confirmDialogActive = true
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = AppTheme.colors.surface,
                contentColor = AppTheme.colors.error
            ),
            border = BorderStroke(1.dp, AppTheme.colors.gridBorder)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null
            )
        }
    }
    if (confirmDialogActive) {
        SubjectConfirmDeleteScreen(
            onDismiss = {
                confirmDialogActive = false
            },
            onDeleteOneLab = {
                onDeleteOneLab(task.id)
            }
        )
    }
}
@Composable
fun SubjectConfirmDeleteScreen(
    onDismiss: () -> Unit,
    onDeleteOneLab: () -> Unit,
    modifier: Modifier = Modifier
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = AppTheme.colors.surface,
            border = BorderStroke(1.dp, AppTheme.colors.gridBorder),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Подтверждение",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = AppTheme.colors.textPrimary
                )
                Text(
                    text = "Точно удалить?",
                    color = AppTheme.colors.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = AppTheme.colors.textSecondary
                        )
                    ) {
                        Text("Отмена")
                    }
                    Button(
                        onClick = {
                            onDeleteOneLab()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppTheme.colors.error,
                            contentColor = AppTheme.colors.onPrimary
                        )
                    ) {
                        Text("Удалить")
                    }
                }
            }
        }
    }
}
@Composable
fun BoxLabNumber(
    number: String,
    onChangedNumber: (String) -> Unit
) {
    var dialogIsActive by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .height(DEFAULT_BOX_HEIGHT)
            .width(DEFAULT_BOX_WIDTH)
            .background(
                color = AppTheme.colors.surface,
                shape = RoundedCornerShape(CORNER_DEGREE)
            )
            .clickable(
                onClick = {
                    dialogIsActive = !dialogIsActive
                }
            )
            .border(
                width = BOX_BORDER_WIDTH,
                color = AppTheme.colors.gridBorder,
                shape = RoundedCornerShape(CORNER_DEGREE)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            number,
            color = AppTheme.colors.textPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 26.sp
        )
    }
    if (dialogIsActive) {
        DefaultDialogWindow(
            "Номер лабораторной",
            "Номер",
            number,
            onCloseDialog = { dialogIsActive = false },
            onChangedData = { newValue -> onChangedNumber(newValue)
                dialogIsActive = false
            }
        )
    }
}
@Composable
fun BoxLabDescription(
    description: String,
    onChangedDescription: (String) -> Unit
) {
    var dialogIsActive by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    Box(
        modifier = Modifier
            .height(DESCRIPTION_BOX_HEIGHT)
            .width(DESCRIPTION_BOX_WIDTH)
            .background(
                color = AppTheme.colors.surface,
                shape = RoundedCornerShape(CORNER_DEGREE)
            )
            .clickable(
                onClick = { dialogIsActive = !dialogIsActive }
            )
            .border(
                width = BOX_BORDER_WIDTH,
                color = AppTheme.colors.gridBorder,
                shape = RoundedCornerShape(CORNER_DEGREE)
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier
                .padding(8.dp)
                .verticalScroll(scrollState),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                description,
                color = AppTheme.colors.textPrimary
            )
        }
    }
    if (dialogIsActive) {
        DefaultDialogWindow(
            "Тема лабораторной",
            "Тема",
            description,
            onCloseDialog = { dialogIsActive = false },
            onChangedData = { newValue -> onChangedDescription(newValue)
                dialogIsActive = false
            }
        )
    }
}
@Composable
fun StepsStatuses(
    status1: Int,
    status2: Int,
    status3: Int,
    status4: Int,
    onStatusChange: (Int, Int) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (verifyToPlaceStepInUI(status1)) {
            OneStepBox(
                status1,
                changeStatus = {
                        newStatus -> onStatusChange(1, newStatus)
                }
            )
        }
        if (verifyToPlaceStepInUI(status2)) {
            OneStepBox(
                status2,
                changeStatus = {
                        newStatus -> onStatusChange(2, newStatus)
                }
            )
        }
        if (verifyToPlaceStepInUI(status3)) {
            OneStepBox(
                status3,
                changeStatus = {
                        newStatus -> onStatusChange(3, newStatus)
                }
            )
        }
        if (verifyToPlaceStepInUI(status4)) {
            OneStepBox(
                status4,
                changeStatus = {
                        newStatus -> onStatusChange(4, newStatus)
                }
            )
        }
    }
}
@Composable
fun OneStepBox(status: Int, changeStatus: (Int) -> Unit) {
    val isDone = status == DONE
    Box(
        modifier = Modifier
            .height(DEFAULT_BOX_HEIGHT)
            .width(DEFAULT_BOX_WIDTH)
            .background(
                shape = RoundedCornerShape(CORNER_DEGREE),
                color = if (isDone) AppTheme.colors.primaryContainer else AppTheme.colors.surface
            )
            .border(
                width = BOX_BORDER_WIDTH,
                color = if (isDone) AppTheme.colors.primary else AppTheme.colors.gridBorder,
                shape = RoundedCornerShape(CORNER_DEGREE)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            whatToShowInStep(status),
            modifier = Modifier.clickable(
                onClick = {
                    changeStatus(if (status == NOT_DONE) DONE else NOT_DONE)
                }
            ),
            color = if (isDone) AppTheme.colors.primary else AppTheme.colors.textSecondary,
            fontSize = 34.sp
        )
    }
}
@Composable
fun DefaultDialogWindow(
    stringInHead: String,
    stringInField: String,
    stringFromBox: String,
    onCloseDialog: () -> Unit,
    onChangedData: (String) -> Unit
) {
    var rememberedValue by remember { mutableStateOf(stringFromBox) }
    Dialog(
        onCloseDialog
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = AppTheme.colors.surface,
                contentColor = AppTheme.colors.textPrimary
            ),
            border = BorderStroke(1.dp, AppTheme.colors.gridBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    stringInHead,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.colors.textPrimary
                )
                OutlinedTextField(
                    value = rememberedValue,
                    onValueChange = { newValue ->
                        rememberedValue = newValue
                    },
                    label = { Text(stringInField) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppTheme.colors.primary,
                        unfocusedBorderColor = AppTheme.colors.gridBorder,
                        focusedLabelColor = AppTheme.colors.primary,
                        unfocusedLabelColor = AppTheme.colors.textSecondary,
                        focusedTextColor = AppTheme.colors.textPrimary,
                        unfocusedTextColor = AppTheme.colors.textPrimary,
                        cursorColor = AppTheme.colors.primary
                    )
                )
                Row() {
                    Button(
                        onClick = { onChangedData(rememberedValue) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppTheme.colors.primary,
                            contentColor = AppTheme.colors.onPrimary
                        )
                    ) {
                        Text("Изменить")
                    }
                    TextButton(
                        onClick = { onCloseDialog() },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = AppTheme.colors.textSecondary
                        )
                    ) {
                        Text("Отмена")
                    }
                }
            }
        }
    }
}
fun quickChangeIntGrade(stringGrade: String): String {
    return when (stringGrade) {
        "Незачет" -> "0"
        "Зачет" -> "1"
        "2" -> "2"
        "3" -> "3"
        "4" -> "4"
        "5" -> "5"
        else -> "0"
    }
}
@Composable
fun ResultBox(
    status: Boolean,
    onValueChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .height(DEFAULT_BOX_HEIGHT)
            .width(RESULT_BOX_WIDTH)
            .background(
                shape = RoundedCornerShape(CORNER_DEGREE),
                color = if (status) AppTheme.colors.primaryContainer else AppTheme.colors.surface
            )
            .clickable(
                onClick = { onValueChange(!status) }
            )
            .border(
                width = BOX_BORDER_WIDTH,
                color = if (status) AppTheme.colors.primary else AppTheme.colors.gridBorder,
                shape = RoundedCornerShape(CORNER_DEGREE)
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = whatToShowInResult(status),
            contentDescription = null,
            tint = if (status) AppTheme.colors.primary else AppTheme.colors.textSecondary
        )
    }
}
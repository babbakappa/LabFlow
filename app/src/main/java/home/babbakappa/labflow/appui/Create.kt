package home.babbakappa.labflow.appui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.text.isDigitsOnly
import home.babbakappa.labflow.database.database.GRADES
import home.babbakappa.labflow.database.database.PASSES
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun CreateTableScreen(
    onTakeData: (String, Int, Int, String) -> Unit,
    onClickBack: () -> Unit
) {

    var warningWindowActive by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize()
    ) {

        Column(
            modifier = Modifier.fillMaxSize().systemBarsPadding()
        ) {

            DefaultScreenHead(
                "Создание раздела",
                onClickBack
            )
            CreationForm(
                onTakeData = {
                    subjectName, labCount, stepsCount, gradeMethod ->
                    onTakeData(subjectName, labCount, stepsCount, gradeMethod)
                },
                onShowWarning = {
                    warningWindowActive = true
                }
            )

        }

        if (warningWindowActive) {
            CreateScreenWarningScreen(onDismiss = {warningWindowActive = false})
        }

    }

}

@Composable
fun CreationForm(
    onTakeData: (String, Int, Int, String) -> Unit,
    onShowWarning: () -> Unit
) {

    Box(modifier = Modifier
        .fillMaxWidth()
        .fillMaxHeight(0.7f),
        contentAlignment = Alignment.Center
    ) {

        TextFields(
            onTakeData = {
                subjectName, labCount, stepsCount, gradeMethod ->
                onTakeData(subjectName, labCount, stepsCount, gradeMethod)
            },
            onShowWarning = onShowWarning
        )

    }

}

@Composable
fun TextFields(
    onTakeData: (String, Int, Int, String) -> Unit,
    onShowWarning: () -> Unit
) {

    var currentSubjectName by remember { mutableStateOf("") }
    var labCount by remember { mutableStateOf("") }
    var statusCount by remember { mutableStateOf("") }
    var selectedOption by remember { mutableStateOf("") }
    var expandedMenu by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {

        OutlinedTextField(
            value = currentSubjectName,
            onValueChange = { currentSubjectName = it },
            label = { Text("Название предмета") },
            modifier = Modifier.fillMaxWidth(0.8f)
        )

        OutlinedTextField(
            value = labCount,
            onValueChange = {
                if (it.isEmpty() || it.isDigitsOnly()) {
                    labCount = it
                }
            },
            label = { Text("Количество лабораторных") },
            modifier = Modifier.fillMaxWidth(0.8f)
        )

        OutlinedTextField(
            value = statusCount,
            onValueChange = {
                if (it.isEmpty() || it.isDigitsOnly()) {
                    if (it.isNotEmpty() && it.toInt() > 4) {
                        statusCount = "4"
                    }
                    else {
                        statusCount = it
                    }
                }
            },
            label = { Text("Количество этапов (не более 4)") },
            modifier = Modifier.fillMaxWidth(0.8f)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column {

                OutlinedTextField(
                    value = selectedOption,
                    onValueChange = {
                        selectedOption = it
                    },
                    label = { Text("Оценка/Зачёт") },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(0.8f),
                    trailingIcon = {

                        IconButton(
                            onClick = {
                                expandedMenu = true
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null
                            )
                        }

                    }
                )

                DropdownMenu(
                    expanded = expandedMenu,
                    onDismissRequest = {
                        expandedMenu = false
                    }
                ) {
                    DropdownMenuItem(
                        onClick = {
                            selectedOption = GRADES
                            expandedMenu = false
                        },
                        text = { Text(GRADES) }
                    )
                    DropdownMenuItem(
                        onClick = {
                            selectedOption = PASSES
                            expandedMenu = false
                        },
                        text = { Text(PASSES) }
                    )
                }

            }

        }

        Button(
            onClick = {
                if (
                    currentSubjectName.isEmpty()
                    || labCount.isEmpty()
                    || statusCount.isEmpty()
                    || selectedOption.isEmpty()
                    )
                {
                    onShowWarning()
                }
                else {

                    onTakeData(
                        currentSubjectName,
                        labCount.toInt(),
                        statusCount.toInt(),
                        selectedOption
                    )

                }
            }
        ) {
            Text("Создать")
        }

    }

}

@Composable
fun CreateScreenWarningScreen(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Предупреждение", fontWeight = FontWeight.Bold, fontSize = 20.sp
                )

                Text(
                    text = "Не все поля заполнены!"
                )

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(text = "Ок")
                }
            }
        }
    }
}

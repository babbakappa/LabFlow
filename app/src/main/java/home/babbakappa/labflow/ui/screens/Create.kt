/*
 * Create.kt
 *
 * Здесь находится экран создания предмета, пользователь вводит
 * название предмета, количество лабораторных и количество этапов
 * выполнения.
 * */

package home.babbakappa.labflow.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.text.isDigitsOnly
import home.babbakappa.labflow.manager.INPUT_FIELD_SHAPE
import home.babbakappa.labflow.ui.theme.AppTheme

/** Экран создания предмета */
@Composable
fun CreateTableScreen(
    onTakeData: (String, Int, Int, String) -> Unit,
    onClickBack: () -> Unit
) {

    var warningWindowActive by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = AppTheme.colors.background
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

/** Часть с полями ввода и кнопкой создания предмета */
@Composable
fun CreationForm(
    onTakeData: (String, Int, Int, String) -> Unit,
    onShowWarning: () -> Unit
) {

    Box(modifier = Modifier
        .fillMaxWidth(),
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

/** Поля ввода данных */
@Composable
fun TextFields(
    onTakeData: (String, Int, Int, String) -> Unit,
    onShowWarning: () -> Unit
) {

    var currentSubjectName by remember { mutableStateOf("") }
    var labCount by remember { mutableStateOf("") }
    var statusCount by remember { mutableStateOf("") }
    var selectedOption by remember { mutableStateOf("") }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.Top),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {

        TextField(
            value = currentSubjectName,
            onValueChange = { currentSubjectName = it },
            label = {
                Text(
                    "Название предмета",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            modifier = Modifier.fillMaxWidth(0.8f),
            shape = RoundedCornerShape(INPUT_FIELD_SHAPE),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = AppTheme.colors.surface,
                unfocusedContainerColor = AppTheme.colors.surface,
                focusedTextColor = AppTheme.colors.textPrimary,
                unfocusedTextColor = AppTheme.colors.textPrimary,
                focusedLabelColor = AppTheme.colors.primary,
                unfocusedLabelColor = AppTheme.colors.textSecondary,
                cursorColor = AppTheme.colors.primary,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent
            )
        )

        TextField(
            value = labCount,
            onValueChange = {
                if (it.isEmpty() || it.isDigitsOnly()) {
                    labCount = it
                }
            },
            label = {
                Text(
                    "Количество лабораторных",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            modifier = Modifier.fillMaxWidth(0.8f),
            shape = RoundedCornerShape(INPUT_FIELD_SHAPE),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = AppTheme.colors.surface,
                unfocusedContainerColor = AppTheme.colors.surface,
                focusedTextColor = AppTheme.colors.textPrimary,
                unfocusedTextColor = AppTheme.colors.textPrimary,
                focusedLabelColor = AppTheme.colors.primary,
                unfocusedLabelColor = AppTheme.colors.textSecondary,
                cursorColor = AppTheme.colors.primary,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent
            )
        )

        TextField(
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
            label = {
                Text(
                    "Количество этапов (не более 4)",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            modifier = Modifier.fillMaxWidth(0.8f),
            shape = RoundedCornerShape(INPUT_FIELD_SHAPE),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = AppTheme.colors.surface,
                unfocusedContainerColor = AppTheme.colors.surface,
                focusedTextColor = AppTheme.colors.textPrimary,
                unfocusedTextColor = AppTheme.colors.textPrimary,
                focusedLabelColor = AppTheme.colors.primary,
                unfocusedLabelColor = AppTheme.colors.textSecondary,
                cursorColor = AppTheme.colors.primary,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent
            )
        )

        Button(
            onClick = {
                if (
                    currentSubjectName.isEmpty()
                    || labCount.isEmpty()
                    || statusCount.isEmpty()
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
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = AppTheme.colors.primary,
                contentColor = AppTheme.colors.onPrimary
            )
        ) {
            Text("Создать")
        }

    }

}

/** Диалоговое окно предупреждения */
@Composable
fun CreateScreenWarningScreen(
    onDismiss: () -> Unit,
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
                    text = "Предупреждение",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = AppTheme.colors.error
                )

                Text(
                    text = "Не все поля заполнены!",
                    color = AppTheme.colors.textPrimary
                )

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppTheme.colors.primary,
                        contentColor = AppTheme.colors.onPrimary
                    )
                ) {
                    Text(text = "Ок")
                }
            }
        }
    }
}

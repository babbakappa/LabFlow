package home.babbakappa.labflow.appui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import home.babbakappa.labflow.manager.AppViewModel
import home.babbakappa.labflow.manager.UIState
import home.babbakappa.labflow.ui.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.net.Uri

@Composable
fun MainHub(vm: AppViewModel, onCloseApp: () -> Unit) {

    val tasks by vm.currentTasks.collectAsStateWithLifecycle()
    val uiState by vm.uiState.collectAsState()
    val currentName by vm.currentSubject.collectAsState()
    val names by vm.allSubjectNames.collectAsState()
    val currentCount by vm.countOfDoneLabsByCurrentSubject.collectAsState()
    val currentHeaders by vm.currentHeaders.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Создаем лаунчер для выбора файла
    val csvPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument() // или GetContent()
    ) { uri: Uri? ->
        // Этот блок сработает, когда пользователь выберет файл
        if (uri != null) {
            vm.importDatabaseFromCsv(context, uri)
        }
    }

    LaunchedEffect(vm.toastFlow, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            withContext(Dispatchers.Main.immediate) {
                vm.toastFlow.collect { message ->
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    when (uiState) {

        UIState.SELECT_SCREEN -> {
            SelectScreen(
                names,
                onClickItem = { newName ->
                    vm.changeCurrentSubject(context, newName)
                    vm.changeUIState(UIState.SUBJECT_SCREEN)
                },
                onClickBack = {
                    onCloseApp()
                },
                onDeleteSubject = {name ->
                    vm.deleteSubject(name)
                },
                onOpenCreateScreen = {
                    vm.changeUIState(UIState.CREATE_SCREEN)
                },
                onExport = { vm.exportDatabaseToCsv(context) },
                onImportData = {
                    csvPickerLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "application/csv"))
                }
            )
        }

        UIState.SUBJECT_SCREEN -> {
            SubjectScreen(tasks,
                currentName,
                onClickBack = {
                    vm.changeUIState(UIState.SELECT_SCREEN)
                },
                onChangedStatus = {statusNumber, newStatus, id -> vm.changeStatusByItsNumber(statusNumber, newStatus, id)},
                onChangedNumber = { newNumber, id -> vm.changeNumber(newNumber, id) },
                onChangedDescription = {newValue, id -> vm.changeDescription(newValue, id)},
                onChangedGrade = {newGrade, id -> vm.changeGrade(newGrade, id)},
                currentCount,
                onChangedResult = {newValue, id -> vm.changeResult(newValue, id)},
                currentHeaders,
                onChangeHeaders = {
                        newList -> vm.changeSubjectHeaders(newList)
                },
                onDeleteOneLab = {
                        id -> vm.deleteLabByID(id)
                },
                onAddNewLab = {
                        formedLab -> vm.addLab(formedLab)
                }
            )
        }

        UIState.CREATE_SCREEN -> {
            CreateTableScreen(
                onTakeData = {
                        subjectName, labCount, stepsCount, gradeMethod ->
                    vm.createNewSubject(subjectName, labCount, stepsCount, gradeMethod)
                    vm.changeUIState(UIState.SELECT_SCREEN)
                },
                onClickBack = { vm.changeUIState(UIState.SELECT_SCREEN) }
            )
        }
    }

}



@Composable
fun DefaultScreenHead(stringInHead: String, arrowBackAction: () -> Unit) {

    BackHandler(enabled = true) {
        arrowBackAction()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.background)
    ) {

        Row(
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Row(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = arrowBackAction
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = null,
                        tint = AppTheme.colors.primary
                    )
                }

                Text(
                    stringInHead,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )

            }

        }

    }

}

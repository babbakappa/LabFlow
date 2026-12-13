package home.babbakappa.labflow.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import home.babbakappa.labflow.manager.MENU_CORNER_SHAPE
import home.babbakappa.labflow.ui.theme.AppTheme

@Composable
fun SelectScreen(
    names: List<String>,
    onClickItem: (String) -> Unit,
    onClickBack: () -> Unit,
    onDeleteSubject: (String) -> Unit,
    onOpenCreateScreen: () -> Unit,
    onExport: () -> Unit,
    onImportData: () -> Unit,
    onExportSpecificSubject: (String) -> Unit
) {

    Surface(
        color = AppTheme.colors.background
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
        ) {
            StartScreenHead(
                stringInHead = "Выбор предмета",
                arrowBackAction = onClickBack
            )

            if (names.isEmpty()) {
                EmptyScreen()
            }
            else {

                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(names) { name ->
                        SubjectItem(
                            name,
                            onClickItem = {
                                    taken -> onClickItem(taken)
                            },
                            onDeleteSubject = {name -> onDeleteSubject(name)},
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.2f)
                                .clickable(
                                    onClick = {
                                        onClickItem(name)
                                    }
                                )
                                .padding(8.dp)
                                .animateItem(),
                            onExportSpecificSubject = {
                                name -> onExportSpecificSubject(name)
                            }
                        )
                    }
                }

            }

            BottomMenuForSelect(
                onOpenCreateScreen = onOpenCreateScreen,
                onImportData = onImportData,
                onExport = onExport
            )
        }

    }

}


@Composable
fun StartScreenHead(stringInHead: String, arrowBackAction: () -> Unit) {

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


@Composable
fun BottomMenuForSelect(
    onOpenCreateScreen: () -> Unit,
    onImportData: () -> Unit,
    onExport: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .background(AppTheme.colors.background)
    ) {

        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Button(
                onClick = onOpenCreateScreen,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTheme.colors.primary,
                    contentColor = AppTheme.colors.onPrimary
                )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                    Text("Создать", fontSize = 10.sp)
                }
            }

            Button(
                onClick = onExport,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTheme.colors.primaryContainer,
                    contentColor = AppTheme.colors.primary
                )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null
                    )
                    Text("Экспорт", fontSize = 10.sp)
                }
            }

            Button(
                onClick = onImportData,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTheme.colors.primaryContainer,
                    contentColor = AppTheme.colors.primary
                )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Upload,
                        contentDescription = null
                    )
                    Text("Импорт", fontSize = 10.sp)
                }
            }
        }

    }

}

@Composable
fun EmptyScreen() {

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "Нет предметов",
            fontSize = 18.sp,
            color = AppTheme.colors.textSecondary
        )

    }

}

@Composable
fun SubjectItem(
    name: String,
    onClickItem: (String) -> Unit,
    onDeleteSubject: (String) -> Unit,
    modifier: Modifier = Modifier,
    onExportSpecificSubject: (String) -> Unit
) {

    var menuIsOpened by remember { mutableStateOf(false) }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = AppTheme.colors.surface,
            contentColor = AppTheme.colors.textPrimary
        ),
        border = BorderStroke(1.dp, AppTheme.colors.gridBorder)
    ) {

        Row (
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = AppTheme.colors.textPrimary,
                modifier = Modifier.weight(1f)
            )

            Column()
            {
                IconButton(
                    onClick = { menuIsOpened = !menuIsOpened }
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = null,
                        tint = AppTheme.colors.textSecondary
                    )
                }
                ThreeDotsMenu(
                    menuIsOpened,
                    onDeleteSubject = {
                        onDeleteSubject(name)
                    },
                    onClose = {
                        menuIsOpened = !menuIsOpened
                    },
                    onExportSpecificSubject = {
                        menuIsOpened = !menuIsOpened
                        onExportSpecificSubject(name)
                    }
                )
            }

        }

    }

}

@Composable
fun ThreeDotsMenu(
    openedMenu: Boolean,
    onClose: () -> Unit,
    onDeleteSubject: () -> Unit,
    onExportSpecificSubject: () -> Unit
) {


    DropdownMenu(
        expanded = openedMenu,
        onDismissRequest = onClose,
        shape = RoundedCornerShape(MENU_CORNER_SHAPE),
        containerColor = AppTheme.colors.surface
    ) {
        DropdownMenuItem(
            text = {
                Text(
                    "Удалить",
                    color = AppTheme.colors.error
                )
            },
            onClick = onDeleteSubject,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = AppTheme.colors.error
                )
            }
        )

        DropdownMenuItem(
            text = {
                Text(
                    "Экспорт",
                    color = AppTheme.colors.textPrimary
                )
            },
            onClick = onExportSpecificSubject,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = null,
                    tint = AppTheme.colors.textPrimary
                )
            }
        )
    }
}
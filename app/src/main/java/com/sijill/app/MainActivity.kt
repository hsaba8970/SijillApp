package com.sijill.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sijill.app.ui.PersonViewModel
import com.sijill.app.ui.screens.PersonDetailScreen
import com.sijill.app.ui.screens.PersonFormScreen
import com.sijill.app.ui.screens.PersonListScreen
import com.sijill.app.ui.theme.SijillTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as SijillApplication
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SijillTheme {
                    SijillNavHost(repository = app.repository)
                }
            }
        }
    }
}

@Composable
private fun SijillNavHost(repository: com.sijill.app.data.PersonRepository) {
    val navController = rememberNavController()
    val viewModel: PersonViewModel = viewModel(
        factory = PersonViewModel.Factory(repository)
    )
    val listUiState by viewModel.listUiState.collectAsState()

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            PersonListScreen(
                uiState = listUiState,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onFilterChange = viewModel::onFilterChange,
                onRecordClick = { id -> navController.navigate("detail/$id") },
                onAddClick = { navController.navigate("form/0") },
                onAddSampleData = viewModel::addSampleData
            )
        }

        composable(
            route = "detail/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: 0L
            val record by viewModel.getRecordById(id).collectAsState(initial = null)
            PersonDetailScreen(
                record = record,
                onBackClick = { navController.popBackStack() },
                onEditClick = { editId -> navController.navigate("form/$editId") },
                onDeleteConfirm = { toDelete ->
                    viewModel.deleteRecord(toDelete) {
                        navController.popBackStack()
                    }
                }
            )
        }

        composable(
            route = "form/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: 0L
            val existingRecord by if (id > 0L) {
                viewModel.getRecordById(id).collectAsState(initial = null)
            } else {
                androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(null) }
            }

            PersonFormScreen(
                existingRecord = existingRecord,
                onBackClick = { navController.popBackStack() },
                onSave = { record ->
                    viewModel.saveRecord(record) { savedId ->
                        navController.popBackStack()
                        if (id == 0L) {
                            navController.navigate("detail/$savedId")
                        }
                    }
                }
            )
        }
    }
}

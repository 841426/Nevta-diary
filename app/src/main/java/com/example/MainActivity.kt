package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppGateState
import com.example.ui.MainTab
import com.example.ui.NevtaViewModel
import com.example.ui.components.DuplicateEntryDialog
import com.example.ui.components.EditDeleteEntryDialog
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AdminScriptConfigScreen
import com.example.ui.screens.DiaryListScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.NevtaDiaryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NevtaDiaryTheme {
                NevtaDiaryRoot()
            }
        }
    }
}

@Composable
fun NevtaDiaryRoot(
    viewModel: NevtaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val speechState by viewModel.speechState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val strings = stringsFor(uiState.language)

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    CompositionLocalProvider(LocalAppStrings provides strings) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (uiState.gateState) {
                AppGateState.LOADING -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                AppGateState.ONBOARDING -> {
                    OnboardingScreen(
                        selectedLanguage = uiState.language,
                        onLanguageChange = { lang -> viewModel.setLanguage(lang, showConfirmation = false) },
                        onSetupComplete = viewModel::completeOnboarding
                    )
                }

                AppGateState.WELCOME -> {
                    WelcomeScreen(
                        editorName = uiState.editorName,
                        familyTitle = uiState.familyTitle,
                        greeting = viewModel.getTimeBasedGreeting(),
                        onContinue = viewModel::dismissWelcome
                    )
                }

                AppGateState.MAIN -> {
                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = uiState.currentTab == MainTab.HOME,
                                    onClick = { viewModel.selectTab(MainTab.HOME) },
                                    icon = {
                                        Icon(
                                            imageVector = if (uiState.currentTab == MainTab.HOME) {
                                                Icons.Rounded.Home
                                            } else {
                                                Icons.Outlined.Home
                                            },
                                            contentDescription = strings.navHome
                                        )
                                    },
                                    label = { Text(strings.navHome) },
                                    modifier = Modifier.testTag("nav_tab_home")
                                )
                                NavigationBarItem(
                                    selected = uiState.currentTab == MainTab.LIST,
                                    onClick = { viewModel.selectTab(MainTab.LIST) },
                                    icon = {
                                        Icon(
                                            imageVector = if (uiState.currentTab == MainTab.LIST) {
                                                Icons.Rounded.Book
                                            } else {
                                                Icons.Outlined.Book
                                            },
                                            contentDescription = strings.navList
                                        )
                                    },
                                    label = { Text(strings.navList) },
                                    modifier = Modifier.testTag("nav_tab_list")
                                )
                                NavigationBarItem(
                                    selected = uiState.currentTab == MainTab.SETTINGS,
                                    onClick = { viewModel.selectTab(MainTab.SETTINGS) },
                                    icon = {
                                        Icon(
                                            imageVector = if (uiState.currentTab == MainTab.SETTINGS) {
                                                Icons.Rounded.Settings
                                            } else {
                                                Icons.Outlined.Settings
                                            },
                                            contentDescription = strings.navSettings
                                        )
                                    },
                                    label = { Text(strings.navSettings) },
                                    modifier = Modifier.testTag("nav_tab_settings")
                                )
                            }
                        }
                    ) { innerPadding ->
                        when (uiState.currentTab) {
                            MainTab.HOME -> HomeScreen(
                                uiState = uiState,
                                speechState = speechState,
                                onStartVoice = viewModel::startVoiceInput,
                                onStopVoice = viewModel::stopVoiceInput,
                                onNaamChange = viewModel::onNaamChanged,
                                onPataChange = viewModel::onPataChanged,
                                onRakamChange = viewModel::onRakamChanged,
                                onSaveClick = { viewModel.saveCurrentEntry(force = false) },
                                onClearForm = viewModel::clearForm,
                                onEntryClick = viewModel::openEditEntry,
                                onViewAllClick = { viewModel.selectTab(MainTab.LIST) },
                                modifier = Modifier.padding(innerPadding)
                            )

                            MainTab.LIST -> DiaryListScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::onSearchQueryChanged,
                                onRefresh = { viewModel.refreshEntries(silent = false) },
                                onSyncPending = viewModel::syncPendingManually,
                                onEntryClick = viewModel::openEditEntry,
                                onExportPdf = viewModel::exportPdfToUri,
                                onExportCsv = viewModel::exportCsvToUri,
                                onBackToHome = { viewModel.selectTab(MainTab.HOME) },
                                modifier = Modifier.padding(innerPadding)
                            )

                            MainTab.SETTINGS -> SettingsScreen(
                                uiState = uiState,
                                onLanguageSelected = { lang -> viewModel.setLanguage(lang, showConfirmation = true) },
                                onUpdateEditorName = viewModel::updateEditorNameInSettings,
                                onUpdateFamilyTitle = viewModel::updateFamilyTitleInSettings,
                                onSyncPending = viewModel::syncPendingManually,
                                onRefreshFromServer = { viewModel.refreshEntries(silent = false) },
                                onOpenAdminScriptConfig = viewModel::openAdminScriptScreen,
                                onBackToHome = { viewModel.selectTab(MainTab.HOME) },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }

            // Duplicate Entry Confirmation Dialog
            uiState.duplicateDialog?.let { dupState ->
                DuplicateEntryDialog(
                    state = dupState,
                    onConfirmForce = viewModel::confirmDuplicateForceSave,
                    onDismiss = viewModel::dismissDuplicateDialog
                )
            }

            // Edit / Delete Entry Dialog
            uiState.selectedEntryForEdit?.let { selected ->
                EditDeleteEntryDialog(
                    entry = selected,
                    isMutating = uiState.isMutatingEntry,
                    onUpdate = viewModel::updateSelectedEntry,
                    onDelete = viewModel::deleteSelectedEntry,
                    onForceSyncConflict = { viewModel.forceSyncConflict(selected) },
                    onDismiss = viewModel::dismissEditEntry
                )
            }

            // Apps Script Setup / Protected Link Editor Screen
            if (uiState.showAdminScriptScreen) {
                AdminScriptConfigScreen(
                    currentUrl = uiState.appsScriptUrl,
                    savedPin = uiState.adminPin,
                    onSaveConfig = viewModel::saveAdminScriptConfig,
                    onClearUrl = viewModel::clearAppsScriptUrl,
                    onCodeCopied = viewModel::notifyCodeCopied,
                    onClose = viewModel::closeAdminScriptScreen
                )
            }
        }
    }
}

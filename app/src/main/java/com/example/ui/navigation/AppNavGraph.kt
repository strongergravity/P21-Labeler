package com.example.ui.navigation

import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.ConnectionsScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SavedLabelsScreen
import com.example.viewmodel.LabelPrinterViewModel
import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object ConnectionsRoute

@Serializable
object SavedLabelsRoute

@Serializable
object EditorRoute

@Composable
fun P21NavHost(viewModel: LabelPrinterViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val printerState by viewModel.printerState.collectAsStateWithLifecycle()
    val printerSettings by viewModel.printerSettings.collectAsStateWithLifecycle()
    val pairedDevices by viewModel.pairedDevices.collectAsStateWithLifecycle()
    val discoveredDevices by viewModel.discoveredDevices.collectAsStateWithLifecycle()
    val savedLabels by viewModel.savedLabels.collectAsStateWithLifecycle()
    val editorDraft by viewModel.editorDraft.collectAsStateWithLifecycle()

    var hasPermissions by remember { mutableStateOf(viewModel.hasBluetoothPermissions()) }
    var isBtEnabled by remember { mutableStateOf(viewModel.isBluetoothEnabled()) }
    var connectAfterPermission by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasPermissions = results.values.all { it } || viewModel.hasBluetoothPermissions()
        if (hasPermissions) {
            viewModel.refreshPairedDevices()
            if (connectAfterPermission) {
                connectAfterPermission = false
                if (!printerSettings.preferredAddress.isNullOrBlank()) {
                    viewModel.connectToPreferredPrinter()
                } else {
                    navController.navigate(ConnectionsRoute)
                }
            }
        } else {
            connectAfterPermission = false
        }
    }

    val enableBtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isBtEnabled = result.resultCode == Activity.RESULT_OK || viewModel.isBluetoothEnabled()
        if (isBtEnabled && hasPermissions) {
            viewModel.refreshPairedDevices()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { outerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(outerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = HomeRoute
            ) {
                composable<HomeRoute> {
                    HomeScreen(
                        printerState = printerState,
                        printerSettings = printerSettings,
                        savedLabelCount = savedLabels.size,
                        onConnectClick = {
                            hasPermissions = viewModel.hasBluetoothPermissions()
                            isBtEnabled = viewModel.isBluetoothEnabled()
                            when {
                                !hasPermissions -> {
                                    connectAfterPermission = true
                                    permissionLauncher.launch(viewModel.requiredBluetoothPermissions())
                                }
                                !isBtEnabled && viewModel.isBluetoothAvailable() -> {
                                    enableBtLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                                }
                                printerSettings.preferredAddress.isNullOrBlank() -> {
                                    navController.navigate(ConnectionsRoute)
                                }
                                else -> {
                                    viewModel.connectToPreferredPrinter()
                                }
                            }
                        },
                        onDisconnectClick = { viewModel.disconnectPrinter() },
                        onRefreshBatteryClick = { viewModel.refreshBattery() },
                        onOpenConnections = {
                            hasPermissions = viewModel.hasBluetoothPermissions()
                            isBtEnabled = viewModel.isBluetoothEnabled()
                            navController.navigate(ConnectionsRoute)
                        },
                        onCreateNewLabel = {
                            viewModel.startNewLabel()
                            navController.navigate(EditorRoute)
                        },
                        onOpenSavedLabels = {
                            navController.navigate(SavedLabelsRoute)
                        }
                    )
                }

                composable<ConnectionsRoute> {
                    ConnectionsScreen(
                        hasBluetoothPermissions = hasPermissions,
                        isBluetoothEnabled = isBtEnabled,
                        printerState = printerState,
                        printerSettings = printerSettings,
                        pairedDevices = pairedDevices,
                        discoveredDevices = discoveredDevices,
                        onRequestPermissions = {
                            permissionLauncher.launch(viewModel.requiredBluetoothPermissions())
                        },
                        onRequestEnableBluetooth = {
                            if (viewModel.isBluetoothAvailable()) {
                                enableBtLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                            }
                        },
                        onRefreshPaired = {
                            hasPermissions = viewModel.hasBluetoothPermissions()
                            isBtEnabled = viewModel.isBluetoothEnabled()
                            viewModel.refreshPairedDevices()
                        },
                        onStartScan = { viewModel.startDeviceScan() },
                        onStopScan = { viewModel.stopDeviceScan() },
                        onConnectDevice = { viewModel.connectToDevice(it) },
                        onDisconnect = { viewModel.disconnectPrinter() },
                        onSetDefaultDevice = { viewModel.setPreferredPrinter(it) },
                        onAlignAndFeedRoll = { viewModel.alignAndFeedRoll() },
                        onUpdateDensity = { viewModel.updateDensity(it) },
                        onUpdateGapMm = { viewModel.updateGapMm(it) },
                        onUpdateTransport = { viewModel.updateTransportPreference(it) },
                        onNavigateBack = {
                            viewModel.stopDeviceScan()
                            navController.popBackStack()
                        }
                    )
                }

                composable<SavedLabelsRoute> {
                    SavedLabelsScreen(
                        labels = savedLabels,
                        onOpenLabel = { draft ->
                            viewModel.openDraftInEditor(draft)
                            navController.navigate(EditorRoute)
                        },
                        onCreateNewLabel = {
                            viewModel.startNewLabel()
                            navController.navigate(EditorRoute)
                        },
                        onDuplicateLabel = { draft ->
                            viewModel.duplicateSavedLabel(draft)
                        },
                        onDeleteLabel = { id ->
                            viewModel.deleteSavedLabel(id)
                        },
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable<EditorRoute> {
                    EditorScreen(
                        draft = editorDraft,
                        printerState = printerState,
                        onTitleChange = { viewModel.updateTitle(it) },
                        onTextChange = { viewModel.updateText(it) },
                        onFontChange = { viewModel.updateFont(it) },
                        onFontSizeChange = { viewModel.updateFontSize(it) },
                        onBoldChange = { viewModel.updateBold(it) },
                        onItalicChange = { viewModel.updateItalic(it) },
                        onHorizontalAlignChange = { viewModel.updateHorizontalAlign(it) },
                        onVerticalAlignChange = { viewModel.updateVerticalAlign(it) },
                        onWordWrapChange = { viewModel.updateWordWrap(it) },
                        onClipArtChange = { viewModel.updateClipArt(it) },
                        onClipArtPositionChange = { viewModel.updateClipArtPosition(it) },
                        onSaveLabel = { title -> viewModel.saveCurrentLabel(title) },
                        onPrintLabel = { viewModel.printCurrentLabel() },
                        onAlignAndFeedRoll = { viewModel.alignAndFeedRoll() },
                        onOpenConnections = {
                            hasPermissions = viewModel.hasBluetoothPermissions()
                            isBtEnabled = viewModel.isBluetoothEnabled()
                            navController.navigate(ConnectionsRoute)
                        },
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

package com.rizkidamararum0002.pacecounter.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.rizkidamararum0002.pacecounter.R
import com.rizkidamararum0002.pacecounter.database.PaceDb
import com.rizkidamararum0002.pacecounter.model.PaceHistory
import com.rizkidamararum0002.pacecounter.util.SettingsPreferences
import com.rizkidamararum0002.pacecounter.util.ViewModelFactory
import com.rizkidamararum0002.pacecounter.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHistoryScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    historyId: Long? = null
) {
    val context = LocalContext.current
    val database = PaceDb.getInstance(context)
    val preferences = SettingsPreferences(context)
    val factory = ViewModelFactory(database.dao, preferences)
    val viewModel: MainViewModel = viewModel(factory = factory)

    val activeHistory by viewModel.activeHistory.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    val modeEasy = stringResource(R.string.mode_easy)
    val modeModerate = stringResource(R.string.mode_moderate)
    val modeFast = stringResource(R.string.mode_fast)
    val paceModes = listOf(modeEasy, modeModerate, modeFast)
    val paceValueWithUnit = stringResource(R.string.pace_value_with_unit)

    var jarakText by remember { mutableStateOf("") }
    var menitText by remember { mutableStateOf("") }
    var detikText by remember { mutableStateOf("") }
    var modeText by remember { mutableStateOf(paceModes[0]) }
    var tanggalText by remember { mutableStateOf("") }
    val showDeleteDialog = remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }

    val editingHistoryId = historyId?.takeIf { it != -1L }
    val isEditMode = editingHistoryId != null

    LaunchedEffect(historyId, activeHistory) {
        if (editingHistoryId != null) {
            val history = activeHistory.find { it.id == editingHistoryId }
            if (history != null) {
                jarakText = history.jarak.toString()
                menitText = history.menit.toString()
                detikText = history.detik.toString()
                modeText = history.mode
                tanggalText = history.tanggal
            }
        }
    }

    if (showDeleteDialog.value) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog.value = false },
            title = { Text(stringResource(R.string.dialog_delete_title), color = MaterialTheme.colorScheme.surface)},
            text = { Text(stringResource(R.string.dialog_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (isEditMode) {
                            val history = activeHistory.find { it.id == historyId }
                            if (history != null) {
                                viewModel.pindahkanKeRecycleBin(history)
                            }
                        }
                        showDeleteDialog.value = false
                        navController.popBackStack()
                    }
                ) {
                    Text(stringResource(R.string.btn_confirm_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog.value = false }) {
                    Text(stringResource(R.string.btn_cancel_delete))
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface
                ),
                title = { Text(if (isEditMode) stringResource(R.string.history_title) else stringResource(R.string.pace_calculator_title)
                ) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    if (isEditMode) {
                        IconButton(onClick = { showDeleteDialog.value = true }) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                        }
                    }
                    IconButton(
                        onClick = {
                            if (jarakText.isNotBlank() && menitText.isNotBlank()) {
                                val jarakDouble = jarakText.toDoubleOrNull() ?: 0.0
                                val menitInt = menitText.toIntOrNull() ?: 0
                                val detikInt = detikText.toIntOrNull() ?: 0
                                val totalMenit = menitInt + detikInt / 60.0
                                val paceValue = if (jarakDouble > 0) totalMenit / jarakDouble else 0.0
                                val paceMinutes = paceValue.toInt()
                                val paceSeconds = ((paceValue - paceMinutes) * 60).toInt()
                                val paceFormatted = paceValueWithUnit.format(
                                    String.format(Locale.US, "%d:%02d", paceMinutes, abs(paceSeconds))
                                )
                                val tglStr = if (isEditMode && tanggalText.isNotBlank()) tanggalText else SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

                                if (editingHistoryId != null) {
                                    val updatedHistory = PaceHistory(
                                        id = editingHistoryId,
                                        jarak = jarakDouble,
                                        menit = menitInt,
                                        detik = detikInt,
                                        pace = paceFormatted,
                                        mode = modeText,
                                        tanggal = tglStr,
                                        isDeleted = false
                                    )
                                    viewModel.updateHistory(updatedHistory)
                                } else {
                                    viewModel.simpanHistory(jarakDouble, "$menitInt:$detikInt", paceFormatted, modeText, tglStr)
                                }
                                navController.popBackStack()
                            }
                        }
                    ) {
                        Icon(Icons.Default.Check, contentDescription = stringResource(R.string.save))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = jarakText,
                onValueChange = { jarakText = it },
                label = { Text(stringResource(R.string.jarak_label)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            OutlinedTextField(
                value = menitText,
                onValueChange = { menitText = it },
                label = { Text(stringResource(R.string.menit)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = detikText,
                onValueChange = { detikText = it },
                label = { Text(stringResource(R.string.detik)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = modeText,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.pace_mode_label)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryEditable, enabled = true)
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(if (isDarkMode) androidx.compose.ui.graphics.Color(0xFF2D2D2D) else androidx.compose.ui.graphics.Color(0xFF16213E))
                ) {
                    paceModes.forEach { mode ->
                        DropdownMenuItem(
                            text = { Text(mode, color = androidx.compose.ui.graphics.Color.White) },
                            onClick = {
                                modeText = mode
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

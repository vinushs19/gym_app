package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.ChartPoint
import com.example.domain.DateUtils
import com.example.domain.MeasurementDelta
import com.example.model.BodyMeasurement
import com.example.ui.components.DateSelectorDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProgressionLineChart
import com.example.ui.components.formatNumber
import com.example.ui.theme.CoralRose
import com.example.ui.theme.ElectricTeal
import com.example.ui.theme.VoltLime

@Composable
fun MeasurementsTabContent(
    measurements: List<BodyMeasurement>,
    deltas: List<MeasurementDelta>,
    bodyWeightTrend: List<ChartPoint>,
    onSaveMeasurement: (
        measurementId: String?,
        dateKey: String,
        bodyWeightKg: Double,
        chestCm: Double?,
        waistCm: Double?,
        bicepsCm: Double?,
        forearmCm: Double?,
        shoulderCm: Double?,
        thighCm: Double?,
        calfCm: Double?,
        notes: String?
    ) -> Unit,
    onDeleteMeasurement: (String) -> Unit
) {
    var editingMeasurement by remember { mutableStateOf<BodyMeasurement?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog || editingMeasurement != null) {
        BodyMeasurementEditorDialog(
            existing = editingMeasurement,
            onDismiss = {
                showAddDialog = false
                editingMeasurement = null
            },
            onConfirm = { id, dateKey, weight, chest, waist, biceps, forearm, shoulder, thigh, calf, notes ->
                onSaveMeasurement(id, dateKey, weight, chest, waist, biceps, forearm, shoulder, thigh, calf, notes)
                showAddDialog = false
                editingMeasurement = null
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Body Measurements",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Compare previous vs current measurements over time",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("add_measurement_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add")
            }
        }

        if (measurements.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Filled.MonitorWeight,
                title = "No body measurements logged",
                subtitle = "Record body weight (kg) and circumferences (chest, waist, biceps, forearm, shoulder, thigh, calf) to track true physical changes.",
                actionLabel = "Record Baseline",
                onAction = { showAddDialog = true }
            )
        } else {
            // Body Weight Trend Chart
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Body Weight Trend (kg)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ProgressionLineChart(
                        points = bodyWeightTrend,
                        lineColor = ElectricTeal,
                        primaryLabel = "Body Weight (kg)",
                        unitSuffix = " kg"
                    )
                }
            }

            // Comparison Table: Previous vs Current
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Previous vs Current Comparison",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "METRIC",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1.3f)
                        )
                        Text(
                            text = "PREV",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.9f)
                        )
                        Text(
                            text = "CURRENT",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "CHANGE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    deltas.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${row.label} (${row.unit})",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1.3f)
                            )
                            Text(
                                text = row.previousValue?.let { formatNumber(it) } ?: "—",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.9f)
                            )
                            Text(
                                text = row.currentValue?.let { formatNumber(it) } ?: "—",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f)
                            )
                            val deltaStr = row.delta?.let { d ->
                                val sign = if (d > 0) "+" else ""
                                "$sign${formatNumber(d)}"
                            } ?: "—"
                            val deltaColor = when {
                                row.delta == null -> MaterialTheme.colorScheme.onSurfaceVariant
                                row.label == "Waist" && row.delta < 0 -> VoltLime
                                row.label == "Waist" && row.delta > 0 -> CoralRose
                                row.delta > 0 -> VoltLime
                                row.delta < 0 -> ElectricTeal
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Text(
                                text = deltaStr,
                                style = MaterialTheme.typography.labelSmall,
                                color = deltaColor,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }

            // Measurement History Entries
            Text(
                text = "Measurement Log (${measurements.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            measurements.forEach { m ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = DateUtils.formatFullDate(m.dateKey),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Body Weight: ${formatNumber(m.bodyWeightKg)} kg",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { editingMeasurement = m },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = "Edit measurement",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteMeasurement(m.id) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Delete measurement",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        val parts = buildList {
                            m.chestCm?.let { add("Chest ${formatNumber(it)}cm") }
                            m.waistCm?.let { add("Waist ${formatNumber(it)}cm") }
                            m.bicepsCm?.let { add("Biceps ${formatNumber(it)}cm") }
                            m.forearmCm?.let { add("Forearm ${formatNumber(it)}cm") }
                            m.shoulderCm?.let { add("Shoulder ${formatNumber(it)}cm") }
                            m.thighCm?.let { add("Thigh ${formatNumber(it)}cm") }
                            m.calfCm?.let { add("Calf ${formatNumber(it)}cm") }
                        }
                        if (parts.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = parts.joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        m.notes?.takeIf { it.isNotBlank() }?.let { note ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BodyMeasurementEditorDialog(
    existing: BodyMeasurement?,
    onDismiss: () -> Unit,
    onConfirm: (
        id: String?,
        dateKey: String,
        bodyWeightKg: Double,
        chestCm: Double?,
        waistCm: Double?,
        bicepsCm: Double?,
        forearmCm: Double?,
        shoulderCm: Double?,
        thighCm: Double?,
        calfCm: Double?,
        notes: String?
    ) -> Unit
) {
    var dateKey by remember { mutableStateOf(existing?.dateKey ?: DateUtils.todayKey()) }
    var weightText by remember { mutableStateOf(existing?.bodyWeightKg?.let(::formatNumber) ?: "") }
    var chestText by remember { mutableStateOf(existing?.chestCm?.let(::formatNumber) ?: "") }
    var waistText by remember { mutableStateOf(existing?.waistCm?.let(::formatNumber) ?: "") }
    var bicepsText by remember { mutableStateOf(existing?.bicepsCm?.let(::formatNumber) ?: "") }
    var forearmText by remember { mutableStateOf(existing?.forearmCm?.let(::formatNumber) ?: "") }
    var shoulderText by remember { mutableStateOf(existing?.shoulderCm?.let(::formatNumber) ?: "") }
    var thighText by remember { mutableStateOf(existing?.thighCm?.let(::formatNumber) ?: "") }
    var calfText by remember { mutableStateOf(existing?.calfCm?.let(::formatNumber) ?: "") }
    var notesText by remember { mutableStateOf(existing?.notes ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        DateSelectorDialog(
            initialDateKey = dateKey,
            onDateSelected = { dateKey = it },
            onDismiss = { showDatePicker = false }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (existing == null) "Log Body Measurements" else "Edit Body Measurements")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(DateUtils.formatFullDate(dateKey))
                }

                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Body Weight (kg) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("measurement_weight_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasurementField("Chest (cm)", chestText, { chestText = it }, Modifier.weight(1f))
                    MeasurementField("Waist (cm)", waistText, { waistText = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasurementField("Biceps (cm)", bicepsText, { bicepsText = it }, Modifier.weight(1f))
                    MeasurementField("Forearm (cm)", forearmText, { forearmText = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasurementField("Shoulder (cm)", shoulderText, { shoulderText = it }, Modifier.weight(1f))
                    MeasurementField("Thigh (cm)", thighText, { thighText = it }, Modifier.weight(1f))
                }
                MeasurementField("Calf (cm)", calfText, { calfText = it }, Modifier.fillMaxWidth())

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Optional notes") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                validationError?.let { err ->
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val weight = weightText.trim().toDoubleOrNull()
                    if (weight == null || weight !in 20.0..400.0) {
                        validationError = "Enter a valid body weight (20–400 kg)."
                        return@Button
                    }
                    fun parseOpt(raw: String, name: String, min: Double, max: Double): Double? {
                        val trimmed = raw.trim()
                        if (trimmed.isEmpty()) return null
                        val v = trimmed.toDoubleOrNull()
                        if (v == null || v !in min..max) {
                            throw IllegalArgumentException("$name must be between $min and $max cm.")
                        }
                        return v
                    }
                    try {
                        onConfirm(
                            existing?.id,
                            dateKey,
                            weight,
                            parseOpt(chestText, "Chest", 30.0, 250.0),
                            parseOpt(waistText, "Waist", 30.0, 250.0),
                            parseOpt(bicepsText, "Biceps", 10.0, 100.0),
                            parseOpt(forearmText, "Forearm", 10.0, 100.0),
                            parseOpt(shoulderText, "Shoulder", 40.0, 250.0),
                            parseOpt(thighText, "Thigh", 20.0, 150.0),
                            parseOpt(calfText, "Calf", 15.0, 100.0),
                            notesText.trim().takeIf { it.isNotEmpty() }
                        )
                    } catch (e: IllegalArgumentException) {
                        validationError = e.message
                    }
                },
                modifier = Modifier.testTag("save_measurement_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun MeasurementField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
    )
}

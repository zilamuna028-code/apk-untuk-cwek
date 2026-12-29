package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.PeriodEntry
import com.example.domain.model.PeriodFormMode
import com.example.domain.util.SimpleDate
import com.example.ui.theme.BackgroundIce
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.NavyTintSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SapphireTintSoft
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SteelBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodFormSheet(
    mode: PeriodFormMode,
    isMutating: Boolean,
    errorMessage: String?,
    onSave: (startDate: SimpleDate, endDate: SimpleDate?, notes: String) -> Unit,
    onDeleteRequest: (PeriodEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val initialEntry = (mode as? PeriodFormMode.Edit)?.entry
    val initialStart = initialEntry?.startDate
        ?: (mode as? PeriodFormMode.Create)?.prefillDate
        ?: SimpleDate.today()

    var startDate by remember(mode) { mutableStateOf(initialStart) }
    var isOngoing by remember(mode) { mutableStateOf(initialEntry?.isOngoing ?: false) }
    var endDate by remember(mode) { mutableStateOf(initialEntry?.endDate ?: initialStart.plusDays(4)) }
    var notes by remember(mode) { mutableStateOf(initialEntry?.notes.orEmpty()) }

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = { if (!isMutating) onDismiss() },
        sheetState = sheetState,
        containerColor = PureWhite,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (mode is PeriodFormMode.Edit) "Edit Catatan Haid" else "Catat Haid",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MidnightNavy
                    )
                    Text(
                        text = "Anda boleh menyimpan tanpa tanggal selesai jika masih berlangsung.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SteelBlue
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    enabled = !isMutating,
                    modifier = Modifier.testTag("close_period_form_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup formulir",
                        tint = SteelBlue
                    )
                }
            }

            if (errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NavyTintSoft,
                    border = BorderStroke(1.dp, MidnightNavy.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MidnightNavy,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Start Date Field
            DateFieldRow(
                label = "Tanggal Mulai Haid",
                value = startDate.formatFullIndonesian(),
                icon = Icons.Outlined.CalendarToday,
                onClick = { showStartPicker = true },
                testTag = "start_date_picker_button"
            )

            // Ongoing toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BackgroundIce,
                border = BorderStroke(1.dp, SilverBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Masih Berlangsung",
                            style = MaterialTheme.typography.titleSmall,
                            color = MidnightNavy
                        )
                        Text(
                            text = "Simpan tanpa mengisi tanggal selesai",
                            style = MaterialTheme.typography.labelSmall,
                            color = SteelBlue
                        )
                    }
                    Switch(
                        checked = isOngoing,
                        onCheckedChange = { checked ->
                            isOngoing = checked
                            if (!checked && endDate < startDate) {
                                endDate = startDate
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureWhite,
                            checkedTrackColor = SapphireBlue,
                            uncheckedThumbColor = SteelBlue,
                            uncheckedTrackColor = PureWhite,
                            uncheckedBorderColor = SilverBorder
                        ),
                        modifier = Modifier.testTag("ongoing_switch")
                    )
                }
            }

            // End Date Field
            AnimatedVisibility(visible = !isOngoing) {
                DateFieldRow(
                    label = "Tanggal Selesai Haid",
                    value = endDate.formatFullIndonesian(),
                    icon = Icons.Outlined.EventAvailable,
                    onClick = { showEndPicker = true },
                    testTag = "end_date_picker_button"
                )
            }

            // Live duration badge
            val previewDuration = if (isOngoing) {
                val elapsed = (startDate.daysUntil(SimpleDate.today()) + 1).coerceAtLeast(1)
                "Status: Sedang berlangsung • Hari ke-$elapsed"
            } else if (endDate >= startDate) {
                "Durasi tercatat: ${startDate.daysUntil(endDate) + 1} hari"
            } else {
                "Tanggal selesai harus sama atau setelah tanggal mulai"
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SapphireTintSoft
            ) {
                Text(
                    text = previewDuration,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = SapphireBlue,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            // Notes
            OutlinedTextField(
                value = notes,
                onValueChange = { if (it.length <= 1000) notes = it },
                label = { Text("Catatan tambahan (opsional)") },
                placeholder = { Text("Misal: gejala, intensitas, atau catatan pribadi") },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SapphireBlue,
                    unfocusedBorderColor = SilverBorder,
                    focusedLabelColor = SapphireBlue,
                    unfocusedLabelColor = SteelBlue,
                    focusedTextColor = MidnightNavy,
                    unfocusedTextColor = MidnightNavy
                ),
                supportingText = { Text("${notes.length}/1000", color = SteelBlue) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("period_notes_input")
            )

            // Primary Save Action
            Button(
                onClick = {
                    onSave(startDate, if (isOngoing) null else endDate, notes)
                },
                enabled = !isMutating,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("save_period_button")
            ) {
                if (isMutating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = PureWhite,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (mode is PeriodFormMode.Edit) "Simpan Perubahan" else "Simpan",
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite
                    )
                }
            }

            if (mode is PeriodFormMode.Edit) {
                OutlinedButton(
                    onClick = { onDeleteRequest(mode.entry) },
                    enabled = !isMutating,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MidnightNavy.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("delete_from_form_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = null,
                        tint = MidnightNavy,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Hapus Catatan", color = MidnightNavy)
                }
            }
        }
    }

    if (showStartPicker) {
        SimpleDatePickerDialog(
            initialDate = startDate,
            title = "Pilih Tanggal Mulai Haid",
            onDateSelected = { picked ->
                startDate = picked
                if (endDate < picked) {
                    endDate = picked
                }
                showStartPicker = false
            },
            onDismiss = { showStartPicker = false }
        )
    }

    if (showEndPicker) {
        SimpleDatePickerDialog(
            initialDate = if (endDate >= startDate) endDate else startDate,
            title = "Pilih Tanggal Selesai Haid",
            onDateSelected = { picked ->
                endDate = picked
                showEndPicker = false
            },
            onDismiss = { showEndPicker = false }
        )
    }
}

@Composable
private fun DateFieldRow(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MidnightNavy
        )
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SilverBorder),
            color = BackgroundIce,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clickable(onClick = onClick)
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = SapphireBlue,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MidnightNavy
                )
            }
        }
    }
}

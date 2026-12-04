package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material.icons.filled.VerticalAlignCenter
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ClipArtCatalog
import com.example.model.ClipArtPosition
import com.example.model.ConnectionStatus
import com.example.model.HorizontalTextAlign
import com.example.model.LabelDraft
import com.example.model.LabelFontOption
import com.example.model.PrinterState
import com.example.model.VerticalTextAlign
import com.example.ui.components.ClipArtPickerSheet
import com.example.ui.components.LabelPreviewPane
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    draft: LabelDraft,
    printerState: PrinterState,
    onTitleChange: (String) -> Unit,
    onTextChange: (String) -> Unit,
    onFontChange: (String) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onBoldChange: (Boolean) -> Unit,
    onItalicChange: (Boolean) -> Unit,
    onHorizontalAlignChange: (HorizontalTextAlign) -> Unit,
    onVerticalAlignChange: (VerticalTextAlign) -> Unit,
    onWordWrapChange: (Boolean) -> Unit,
    onClipArtChange: (String?) -> Unit,
    onClipArtPositionChange: (ClipArtPosition) -> Unit,
    onSaveLabel: (String) -> Unit,
    onPrintLabel: () -> Unit,
    onAlignAndFeedRoll: () -> Unit,
    onOpenConnections: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var showClipArtSheet by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var dialogTitleInput by remember(draft.id, draft.title) {
        mutableStateOf(
            draft.title.ifBlank {
                draft.text.trim().lineSequence().firstOrNull()?.take(28).orEmpty()
            }
        )
    }

    val isConnected = printerState.status == ConnectionStatus.CONNECTED
    val clipItem = ClipArtCatalog.findById(draft.iconId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = draft.title.ifBlank { stringResource(R.string.editor_title) },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        IconButton(
                            onClick = {
                                dialogTitleInput = draft.title.ifBlank {
                                    draft.text.trim().lineSequence().firstOrNull()?.take(28).orEmpty()
                                }
                                showSaveDialog = true
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Rename label",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("editor_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.nav_back)
                        )
                    }
                },
                actions = {
                    // Compact Printer Connection Chip
                    Surface(
                        onClick = onOpenConnections,
                        shape = RoundedCornerShape(999.dp),
                        color = if (isConnected) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier.testTag("editor_printer_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isConnected) {
                                    Icons.Filled.BluetoothConnected
                                } else {
                                    Icons.Filled.BluetoothDisabled
                                },
                                contentDescription = "Printer status",
                                modifier = Modifier.size(16.dp),
                                tint = if (isConnected) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Text(
                                text = if (isConnected) {
                                    printerState.batteryPercent?.let { "$it%" } ?: "Ready"
                                } else {
                                    "Offline"
                                },
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            if (draft.title.isBlank()) {
                                dialogTitleInput = draft.text.trim().lineSequence().firstOrNull()?.take(28).orEmpty()
                                showSaveDialog = true
                            } else {
                                onSaveLabel(draft.title)
                            }
                        },
                        modifier = Modifier.testTag("save_label_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Save,
                            contentDescription = stringResource(R.string.save_label)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 4.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onAlignAndFeedRoll,
                        enabled = isConnected && !printerState.isPrinting,
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("editor_align_roll_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VerticalAlignBottom,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Feed")
                    }

                    Button(
                        onClick = {
                            if (isConnected) {
                                onPrintLabel()
                            } else {
                                onOpenConnections()
                            }
                        },
                        enabled = !printerState.isPrinting,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("print_label_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isConnected) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    ) {
                        if (printerState.isPrinting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onSecondary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.printing_label))
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Print,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (isConnected) stringResource(R.string.print_label)
                                else "Connect Printer to Print"
                            )
                        }
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Live 14 x 40 mm Preview Pane
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LabelPreviewPane(
                        draft = draft,
                        showRuler = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                            .testTag("label_preview_pane")
                    )
                }

                // 2. X-Axis & Y-Axis Alignment Buttons RIGHT BELOW the preview pane
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // X-Axis: Left, Center, Right
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AlignToggleButton(
                                selected = draft.horizontalAlign == HorizontalTextAlign.LEFT,
                                icon = Icons.AutoMirrored.Filled.FormatAlignLeft,
                                contentDescription = stringResource(R.string.align_x_left),
                                testTag = "align_x_left",
                                onClick = { onHorizontalAlignChange(HorizontalTextAlign.LEFT) }
                            )
                            AlignToggleButton(
                                selected = draft.horizontalAlign == HorizontalTextAlign.CENTER,
                                icon = Icons.Filled.FormatAlignCenter,
                                contentDescription = stringResource(R.string.align_x_center),
                                testTag = "align_x_center",
                                onClick = { onHorizontalAlignChange(HorizontalTextAlign.CENTER) }
                            )
                            AlignToggleButton(
                                selected = draft.horizontalAlign == HorizontalTextAlign.RIGHT,
                                icon = Icons.AutoMirrored.Filled.FormatAlignRight,
                                contentDescription = stringResource(R.string.align_x_right),
                                testTag = "align_x_right",
                                onClick = { onHorizontalAlignChange(HorizontalTextAlign.RIGHT) }
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(28.dp)
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        )

                        // Y-Axis: Top, Center, Bottom
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AlignToggleButton(
                                selected = draft.verticalAlign == VerticalTextAlign.TOP,
                                icon = Icons.Filled.VerticalAlignTop,
                                contentDescription = stringResource(R.string.align_y_top),
                                testTag = "align_y_top",
                                onClick = { onVerticalAlignChange(VerticalTextAlign.TOP) }
                            )
                            AlignToggleButton(
                                selected = draft.verticalAlign == VerticalTextAlign.CENTER,
                                icon = Icons.Filled.VerticalAlignCenter,
                                contentDescription = stringResource(R.string.align_y_center),
                                testTag = "align_y_center",
                                onClick = { onVerticalAlignChange(VerticalTextAlign.CENTER) }
                            )
                            AlignToggleButton(
                                selected = draft.verticalAlign == VerticalTextAlign.BOTTOM,
                                icon = Icons.Filled.VerticalAlignBottom,
                                contentDescription = stringResource(R.string.align_y_bottom),
                                testTag = "align_y_bottom",
                                onClick = { onVerticalAlignChange(VerticalTextAlign.BOTTOM) }
                            )
                        }
                    }
                }

                // 3. Text Editing Box
                OutlinedTextField(
                    value = draft.text,
                    onValueChange = onTextChange,
                    label = { Text("Label Text") },
                    placeholder = { Text(stringResource(R.string.label_text_hint)) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("label_text_input")
                )

                // 4. Fonts, Font Size & Word Wrap Card
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Typography & Wrapping",
                            style = MaterialTheme.typography.titleMedium
                        )

                        // Font Picker Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LabelFontOption.entries.forEach { fontOption ->
                                FilterChip(
                                    selected = draft.fontId == fontOption.id,
                                    onClick = { onFontChange(fontOption.id) },
                                    label = {
                                        Text(
                                            text = fontOption.displayName,
                                            fontFamily = fontOption.toFontFamily()
                                        )
                                    },
                                    modifier = Modifier.testTag("font_chip_${fontOption.id}")
                                )
                            }
                        }

                        // Font Size Stepper + Slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Font Size",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    IconButton(
                                        onClick = { onFontSizeChange(draft.fontSizeSp - 2f) },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("font_size_decrease")
                                    ) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Decrease font size")
                                    }
                                    Text(
                                        text = "${draft.fontSizeSp.roundToInt()} pt",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    IconButton(
                                        onClick = { onFontSizeChange(draft.fontSizeSp + 2f) },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("font_size_increase")
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Increase font size")
                                    }
                                }
                            }
                            Slider(
                                value = draft.fontSizeSp,
                                onValueChange = onFontSizeChange,
                                valueRange = 10f..42f,
                                modifier = Modifier.testTag("font_size_slider")
                            )
                        }

                        // Bold & Italic Style Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Text Style",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AlignToggleButton(
                                    selected = draft.isBold,
                                    icon = Icons.Filled.FormatBold,
                                    contentDescription = "Bold text",
                                    testTag = "style_bold_button",
                                    onClick = { onBoldChange(!draft.isBold) }
                                )
                                AlignToggleButton(
                                    selected = draft.isItalic,
                                    icon = Icons.Filled.FormatItalic,
                                    contentDescription = "Italicize text",
                                    testTag = "style_italic_button",
                                    onClick = { onItalicChange(!draft.isItalic) }
                                )
                            }
                        }

                        // Word Wrap Switch
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.word_wrap),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = if (draft.wordWrap) {
                                        "Automatically wraps text across lines inside 40 mm width"
                                    } else {
                                        "Single line per Enter key (no auto-wrapping)"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = draft.wordWrap,
                                onCheckedChange = onWordWrapChange,
                                modifier = Modifier.testTag("word_wrap_switch")
                            )
                        }
                    }
                }

                // 5. Monochromatic Clip Art Card
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Monochromatic Clip Art",
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (clipItem != null) {
                                IconButton(
                                    onClick = { onClipArtChange(null) },
                                    modifier = Modifier.testTag("clear_clip_art_icon_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = stringResource(R.string.clear_icon),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (clipItem != null) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White)
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outline,
                                            RoundedCornerShape(10.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = clipItem.icon,
                                        contentDescription = clipItem.name,
                                        tint = Color.Black,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }

                            FilledTonalButton(
                                onClick = { showClipArtSheet = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("open_clip_art_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (clipItem != null) "Change (${clipItem.name})"
                                    else "Choose Clip Art Icon"
                                )
                            }
                        }

                        if (clipItem != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Position:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                ClipArtPosition.entries.forEach { pos ->
                                    FilterChip(
                                        selected = draft.iconPosition == pos,
                                        onClick = { onClipArtPositionChange(pos) },
                                        label = { Text(pos.displayName) },
                                        modifier = Modifier.testTag("clip_art_pos_${pos.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showClipArtSheet) {
        ClipArtPickerSheet(
            selectedIconId = draft.iconId,
            onSelectIcon = onClipArtChange,
            onDismiss = { showClipArtSheet = false }
        )
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Label") },
            text = {
                OutlinedTextField(
                    value = dialogTitleInput,
                    onValueChange = { dialogTitleInput = it },
                    label = { Text(stringResource(R.string.label_title_hint)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_label_title_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onTitleChange(dialogTitleInput)
                        onSaveLabel(dialogTitleInput)
                        showSaveDialog = false
                    },
                    modifier = Modifier.testTag("confirm_save_label_button")
                ) {
                    Text(stringResource(R.string.save_label))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun AlignToggleButton(
    selected: Boolean,
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    FilledIconToggleButton(
        checked = selected,
        onCheckedChange = { onClick() },
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag),
        colors = IconButtonDefaults.filledIconToggleButtonColors(
            checkedContainerColor = MaterialTheme.colorScheme.primary,
            checkedContentColor = MaterialTheme.colorScheme.onPrimary,
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp)
        )
    }
}

package com.example.expensedashboard

import android.content.Context
import android.content.Intent
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.produceState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.expensedashboard.ui.theme.ExpenseDashboardTheme

/**
 * D6: a hero amount card on top, then one info row per field, then Edit and Delete.
 */
@Composable
fun DetailScreen(
    expense: Expense,
    receiptFile: File?,
    receiptVersion: Int,
    onReceiptPicked: (Uri) -> Unit,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    val context = LocalContext.current
    // rememberSaveable: the dialog stays open after a rotation.
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    val spacing = dimensionResource(R.dimen.item_spacing)

    Scaffold(
        topBar = { BackTopBar(title = stringResource(R.string.detail_title), onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.screen_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.section_spacing))
        ) {
            // Hero amount
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding))) {
                    Text(
                        text = stringResource(R.string.label_amount),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.small_spacing)))
                    Text(
                        text = formatAmount(expense.amount, expense.currency),
                        style = MaterialTheme.typography.displayMedium
                    )
                }
            }

            // All fields as info rows
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding))) {
                    InfoRow(stringResource(R.string.label_currency), expense.currency)
                    HorizontalDivider(modifier = Modifier.padding(vertical = spacing))
                    InfoRow(stringResource(R.string.label_category), categoryLabel(expense.category))
                    HorizontalDivider(modifier = Modifier.padding(vertical = spacing))
                    InfoRow(stringResource(R.string.label_date), formatDate(expense.date))
                    HorizontalDivider(modifier = Modifier.padding(vertical = spacing))
                    InfoRow(
                        stringResource(R.string.label_remark),
                        expense.remark ?: stringResource(R.string.no_remark)
                    )
                }
            }

            // Lab 8 Part 4: Share the expense as text, the user picks the app.
            OutlinedButton(
                onClick = { shareExpense(context, expense) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Filled.Share,
                    contentDescription = null,
                    modifier = Modifier.size(dimensionResource(R.dimen.button_icon_size))
                )
                Spacer(modifier = Modifier.width(spacing))
                Text(stringResource(R.string.share))
            }

            // Lab 8 Part 4: the receipt photo of THIS expense only.
            ReceiptCard(
                receiptFile = receiptFile,
                receiptVersion = receiptVersion,
                onReceiptPicked = onReceiptPicked
            )

            // Edit + Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.item_spacing))
            ) {
                Button(onClick = onEdit, modifier = Modifier.weight(1f)) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(dimensionResource(R.dimen.button_icon_size))
                    )
                    Spacer(modifier = Modifier.width(spacing))
                    Text(stringResource(R.string.edit))
                }
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(dimensionResource(R.dimen.button_icon_size))
                    )
                    Spacer(modifier = Modifier.width(spacing))
                    Text(stringResource(R.string.delete))
                }
            }
        }
    }

    // Delete asks first. Confirm deletes and goes back; Cancel changes nothing.
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.delete_dialog_title)) },
            text = { Text(stringResource(R.string.delete_dialog_text)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onConfirmDelete()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(0.6f)
        )
    }
}

/**
 * The receipt card: the saved photo (or a short text when there is none) and a button
 * that opens the system photo picker. The picker needs no permission.
 */
@Composable
private fun ReceiptCard(
    receiptFile: File?,
    receiptVersion: Int,
    onReceiptPicked: (Uri) -> Unit
) {
    val pickPhoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onReceiptPicked(uri) }

    // Load the photo off the main thread; load again when a new photo is saved.
    val photo by produceState<ImageBitmap?>(initialValue = null, receiptFile?.path, receiptVersion) {
        value = receiptFile?.let { file -> withContext(Dispatchers.IO) { loadReceipt(file) } }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding))) {
            Text(
                text = stringResource(R.string.receipt_title),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.item_spacing)))
            val shown = photo
            if (shown != null) {
                Image(
                    bitmap = shown,
                    contentDescription = stringResource(R.string.receipt_photo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = dimensionResource(R.dimen.receipt_max_height))
                        .clip(MaterialTheme.shapes.medium)
                )
            } else {
                Text(
                    text = stringResource(R.string.receipt_none),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.item_spacing)))
            OutlinedButton(
                onClick = {
                    pickPhoto.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Filled.AddCircle,
                    contentDescription = null,
                    modifier = Modifier.size(dimensionResource(R.dimen.button_icon_size))
                )
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.item_spacing)))
                Text(
                    stringResource(
                        if (receiptFile != null) R.string.change_receipt else R.string.add_receipt
                    )
                )
            }
        }
    }
}

/** Reads the saved photo, turned the right way up and made smaller if it is very big. */
private fun loadReceipt(file: File): ImageBitmap? = try {
    val source = ImageDecoder.createSource(file)
    ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
        val longest = maxOf(info.size.width, info.size.height)
        var sample = 1
        while (longest / sample > 1600) sample *= 2
        decoder.setTargetSampleSize(sample)
    }.asImageBitmap()
} catch (e: Exception) {
    null
}

/**
 * Sends the expense as plain text, e.g. "12,000 KHR, Food, 5 March, lunch with friends".
 * createChooser lets the user pick the app (Telegram, Messages, Gmail, ...).
 */
private fun shareExpense(context: Context, expense: Expense) {
    val amount =
        if (expense.currency == CURRENCY_KHR) String.format(Locale.US, "%,.0f KHR", expense.amount)
        else String.format(Locale.US, "%,.2f USD", expense.amount)
    val date = expense.date.format(DateTimeFormatter.ofPattern("d MMMM"))
    val text = listOfNotNull(
        amount,
        categoryLabel(context, expense.category),
        date,
        expense.remark?.takeIf { it.isNotBlank() }
    ).joinToString(", ")

    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(send, context.getString(R.string.share_with)))
}

@Preview(showBackground = true)
@Composable
fun DetailScreenPreview() {
    ExpenseDashboardTheme(dynamicColor = false) {
        DetailScreen(
            expense = previewExpenses.first(),
            receiptFile = null,
            receiptVersion = 0,
            onReceiptPicked = {},
            onBack = {},
            onEdit = {},
            onConfirmDelete = {}
        )
    }
}

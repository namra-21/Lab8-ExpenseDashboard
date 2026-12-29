package com.example.expensedashboard.data

import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import com.example.expensedashboard.Expense
import java.io.File

/**
 * Put YOUR name here: the file is called expenses-<name>.csv.
 */
const val EXPORT_FILE_NAME = "expenses-sreypov.csv"

/**
 * Writes every expense to a CSV file:
 *  1. in the app's own private storage (filesDir),
 *  2. then a copy in the phone's Downloads folder with MediaStore.
 * Needs no permission (Android 10+ lets an app add its own files to Downloads).
 */
class CsvExporter(context: Context) {

    private val appContext = context.applicationContext

    /** Returns the folder the copy went to, for the message: "Download/expenses-sreypov.csv". */
    fun export(expenses: List<Expense>): String {
        val csv = buildCsv(expenses)

        // 1. The app's private storage
        val privateFile = File(appContext.filesDir, EXPORT_FILE_NAME)
        privateFile.writeText(csv)

        // 2. A copy in Downloads
        copyToDownloads(privateFile)

        return "${Environment.DIRECTORY_DOWNLOADS}/$EXPORT_FILE_NAME"
    }

    private fun buildCsv(expenses: List<Expense>): String = buildString {
        appendLine("date,category,amount,currency,remark")
        expenses.forEach { e ->
            appendLine(
                listOf(
                    e.date.toString(),
                    e.category,
                    e.amount.toString(),
                    e.currency,
                    e.remark.orEmpty()
                ).joinToString(",") { csvField(it) }
            )
        }
    }

    /** Puts a value in quotes when it has a comma, a quote or a new line (e.g. a remark). */
    private fun csvField(value: String): String =
        if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }

    private fun copyToDownloads(source: File) {
        val resolver = appContext.contentResolver
        val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI

        // Remove the copy this app made last time, so Downloads keeps one up-to-date file.
        resolver.delete(
            collection,
            "${MediaStore.MediaColumns.DISPLAY_NAME} = ?",
            arrayOf(EXPORT_FILE_NAME)
        )

        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, EXPORT_FILE_NAME)
            put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.MediaColumns.IS_PENDING, 1)   // hidden until the copy is complete
        }
        val uri = resolver.insert(collection, values)
            ?: error("Could not create the file in Downloads")

        resolver.openOutputStream(uri)?.use { out ->
            source.inputStream().use { input -> input.copyTo(out) }
        } ?: error("Could not write the file in Downloads")

        values.clear()
        values.put(MediaStore.MediaColumns.IS_PENDING, 0)  // now visible in the Files app
        resolver.update(uri, values, null, null)
    }
}

package com.example.expensedashboard.data

import android.content.Context
import android.net.Uri
import java.io.File

/**
 * Part 4: one receipt photo per expense, kept on the phone only (never sent to the API).
 * The file is filesDir/receipts/<expense id>.jpg, so it is still there after the app
 * restarts and after the expenses load from the API again (Room is not involved).
 */
class ReceiptStore(context: Context) {

    private val appContext = context.applicationContext
    private val folder = File(appContext.filesDir, "receipts")

    fun fileFor(expenseId: String): File = File(folder, "$expenseId.jpg")

    /** The saved photo of this expense, or null if it has none. */
    fun find(expenseId: String): File? = fileFor(expenseId).takeIf { it.exists() }

    /** Copies the picked photo into filesDir. Blocking: call it on Dispatchers.IO. */
    fun save(expenseId: String, source: Uri) {
        folder.mkdirs()
        val target = fileFor(expenseId)
        val temp = File(folder, "$expenseId.tmp")
        appContext.contentResolver.openInputStream(source)?.use { input ->
            temp.outputStream().use { output -> input.copyTo(output) }
        } ?: error("Could not read the picked photo")
        if (target.exists()) target.delete()
        if (!temp.renameTo(target)) error("Could not save the photo")
    }
}

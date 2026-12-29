package com.example.expensedashboard.data

import com.example.expensedashboard.Expense
import kotlinx.serialization.Serializable
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/**
 * One expense exactly as the API sends and receives it.
 * The Lab 4 Expense class stays as it is; this class only lives at the API edge.
 */
@Serializable
data class ExpenseDto(
    val id: String,
    val amount: Double,
    val currency: String,
    val category: String,
    val remark: String? = null,
    val createdDate: String          // always with a time, e.g. "2026-07-02T00:00:00Z"
)

/** Always prints the seconds and the offset: 2026-07-02T00:00:00Z */
private val API_DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX")

/** API -> app. OffsetDateTime reads "2026-07-02T00:00:00Z" and also "...+07:00" or ".123Z". */
fun ExpenseDto.toExpense(): Expense = Expense(
    id = id,
    amount = amount,
    currency = currency,
    category = category,
    date = OffsetDateTime.parse(createdDate).toLocalDate(),
    remark = remark
)

/** App -> API. The date gets a time (midnight UTC), as the collection shows. */
fun Expense.toDto(): ExpenseDto = ExpenseDto(
    id = id,
    amount = amount,
    currency = currency,
    category = category,
    remark = remark,
    createdDate = date.atStartOfDay().atOffset(ZoneOffset.UTC).format(API_DATE_FORMAT)
)

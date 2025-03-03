package com.sevdesk.lite.invoice.boundary.dto

import com.sevdesk.lite.invoice.entity.Invoice
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime

data class InvoiceResponse(
    val id: Long,
    val status: String,
    val creationDate: OffsetDateTime,
    val dueDate: LocalDate,
    val invoiceNumber: String,
    val quantity: BigDecimal,
    val priceNet: BigDecimal,
    val priceGross: BigDecimal,
    val customer: Customer,
) {
    data class Customer(
        val givenName: String,
        val surname: String,
    )

    companion object {
        fun fromEntity(entity: Invoice) =
            InvoiceResponse(
                entity.id!!,
                entity.status!!.toString(),
                entity.creationDate!!,
                entity.dueDate!!,
                entity.invoiceNumber!!,
                entity.quantity!!,
                entity.priceNet!!,
                entity.priceGross!!,
                Customer(
                    entity.customer!!.givenname!!,
                    entity.customer!!.surname!!,
                ),
            )
    }
}

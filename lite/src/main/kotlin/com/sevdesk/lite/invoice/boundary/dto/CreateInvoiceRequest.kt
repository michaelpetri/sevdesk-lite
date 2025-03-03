package com.sevdesk.lite.invoice.boundary.dto

import java.math.BigDecimal
import java.time.LocalDate

data class CreateInvoiceRequest(
    val invoiceNumber: String,
    val dueDate: LocalDate,
    val quantity: BigDecimal,
    val priceNet: BigDecimal,
    val priceGross: BigDecimal,
    val customer: Customer,
) {
    data class Customer(
        val givenName: String,
        val surname: String,
    )
}

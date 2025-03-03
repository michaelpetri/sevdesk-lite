package com.sevdesk.lite.invoice.control

import com.sevdesk.lite.invoice.entity.Invoice
import com.sevdesk.lite.invoice.value.InvoiceStatus
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.LocalDate
import java.time.OffsetDateTime

@Service
class InvoiceService(
    private val invoiceRepository: InvoiceRepository,
    private val clock: Clock,
) {
    fun getAllInvoices(): List<Invoice> {
        return invoiceRepository.findAll().toList()
    }

    fun getInvoice(id: Long): Invoice {
        return invoiceRepository.findById(id).orElseGet { null }
    }

    fun saveInvoice(invoice: Invoice): Invoice {
        if (!invoice.dueDate!!.isBefore(clock)) {
            throw IllegalArgumentException("Invoice due date must be in the future")
        }

        invoice.creationDate = OffsetDateTime.now(clock)
        invoice.status = InvoiceStatus.OPEN

        return invoiceRepository.save(invoice)
    }

    fun pay(id: Long): Invoice {
        val invoice = invoiceRepository.findById(id).get()

        invoice.status = InvoiceStatus.PAID

        return invoiceRepository.save(invoice)
    }

    private fun LocalDate.isBefore(clock: Clock) = isBefore(OffsetDateTime.now(clock).toLocalDate())
}

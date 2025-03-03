package com.sevdesk.lite.invoice.control

import com.sevdesk.lite.invoice.entity.Invoice
import com.sevdesk.lite.invoice.value.InvoiceStatus
import org.springframework.stereotype.Service
import java.time.OffsetDateTime

@Service
class InvoiceService(
    private val invoiceRepository: InvoiceRepository,
) {
    fun getAllInvoices(): List<Invoice> {
        return invoiceRepository.findAll().toList()
    }

    fun getInvoice(id: Long): Invoice {
        return invoiceRepository.findById(id).orElseGet { null }
    }

    fun saveInvoice(invoice: Invoice): Invoice {
        invoice.creationDate = OffsetDateTime.now()
        return invoiceRepository.save(invoice)
    }

    fun pay(id: Long): Invoice {
        val invoice = invoiceRepository.findById(id).get()

        invoice.status = InvoiceStatus.PAID

        return invoiceRepository.save(invoice)
    }
}

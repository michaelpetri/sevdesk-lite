package com.sevdesk.lite.invoice.boundary

import com.sevdesk.lite.invoice.boundary.dto.CreateInvoiceRequest
import com.sevdesk.lite.invoice.boundary.dto.InvoiceResponse
import com.sevdesk.lite.invoice.control.InvoiceRepository
import com.sevdesk.lite.invoice.control.InvoiceService
import com.sevdesk.lite.invoice.entity.Customer
import com.sevdesk.lite.invoice.entity.Invoice
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/invoices")
@Validated
class InvoiceBoundary(
    private val invoiceRepository: InvoiceRepository,
    private val invoiceService: InvoiceService,
) {
    @GetMapping
    fun getAllInvoices(page: Pageable = Pageable.unpaged()) =
        invoiceService.getAllInvoices().map {
            InvoiceResponse.fromEntity(it)
        }

    @GetMapping("/{id}")
    fun getInvoice(
        @PathVariable("id") id: Long,
    ) = InvoiceResponse.fromEntity(
        invoiceService.getInvoice(id),
    )

    @PostMapping(consumes = [MediaType.APPLICATION_JSON_VALUE])
    fun addInvoice(
        @RequestBody request: CreateInvoiceRequest,
    ) = InvoiceResponse.fromEntity(
        invoiceService.saveInvoice(
            Invoice(
                dueDate = request.dueDate,
                invoiceNumber = request.invoiceNumber,
                quantity = request.quantity,
                priceNet = request.priceNet,
                priceGross = request.priceGross,
                customer =
                    Customer(
                        surname = request.customer.surname,
                        givenname = request.customer.givenName,
                    ),
            ),
        ),
    )

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    fun deleteInvoice(
        @PathVariable("id") id: Long,
    ): Unit = invoiceRepository.softDeleteById(id)

    @PatchMapping("/{id}/pay")
    @ResponseStatus(HttpStatus.OK)
    fun pay(
        @PathVariable("id") id: Long,
    ) = InvoiceResponse.fromEntity(
        invoiceService.pay(id),
    )
}

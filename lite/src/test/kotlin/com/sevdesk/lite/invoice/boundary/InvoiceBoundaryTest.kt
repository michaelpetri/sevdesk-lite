package com.sevdesk.lite.invoice.boundary

import com.sevdesk.lite.invoice.control.InvoiceRepository
import com.sevdesk.lite.invoice.control.InvoiceService
import com.sevdesk.lite.invoice.entity.Customer
import com.sevdesk.lite.invoice.entity.Invoice
import com.sevdesk.lite.invoice.value.InvoiceStatus
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.doNothing
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime

@WebMvcTest(InvoiceBoundary::class)
class InvoiceBoundaryTest(
    @Autowired val mockMvc: MockMvc,
) {
    @MockBean
    private lateinit var invoiceService: InvoiceService

    @MockBean
    private lateinit var invoiceRepository: InvoiceRepository

    @Test
    fun `should return all invoices`() {
        whenever(invoiceService.getAllInvoices()).thenReturn(
            listOf(
                Invoice(
                    id = 1,
                    status = InvoiceStatus.OPEN,
                    creationDate = OffsetDateTime.now(),
                    dueDate = LocalDate.now(),
                    invoiceNumber = "INV-001",
                    quantity = BigDecimal(10),
                    priceNet = BigDecimal(100),
                    priceGross = BigDecimal(119),
                    customer =
                        Customer(
                            id = 1,
                            givenname = "John",
                            surname = "Doe",
                        ),
                ),
                Invoice(
                    id = 2,
                    status = InvoiceStatus.PAID,
                    creationDate = OffsetDateTime.now(),
                    dueDate = LocalDate.now(),
                    invoiceNumber = "INV-002",
                    quantity = BigDecimal(5),
                    priceNet = BigDecimal(50),
                    priceGross = BigDecimal(59.5),
                    customer =
                        Customer(
                            id = 2,
                            givenname = "John",
                            surname = "Wick",
                        ),
                ),
            ),
        )

        mockMvc.get("/invoices").andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$[0].id") { value(1) }
            jsonPath("$[1].id") { value(2) }
        }

        verify(invoiceService, times(1)).getAllInvoices()
    }

    @Test
    fun `should return an invoice by id`() {
        whenever(invoiceService.getInvoice(1)).thenReturn(
            Invoice(
                id = 1,
                status = InvoiceStatus.OPEN,
                creationDate = OffsetDateTime.now(),
                dueDate = LocalDate.now(),
                invoiceNumber = "INV-001",
                quantity = BigDecimal(10),
                priceNet = BigDecimal(100),
                priceGross = BigDecimal(119),
                customer =
                    Customer(
                        id = 1,
                        givenname = "John",
                        surname = "Doe",
                    ),
            ),
        )

        mockMvc.get("/invoices/1")
            .andExpect {
                status { isOk() }
                content { contentType(MediaType.APPLICATION_JSON) }
                jsonPath("$.id") { value(1) }
                jsonPath("$.dueDate") { value("${LocalDate.now()}") }
                jsonPath("$.invoiceNumber") { value("INV-001") }
                jsonPath("$.quantity") { value("10") }
                jsonPath("$.priceNet") { value("100") }
                jsonPath("$.priceGross") { value("119") }
                jsonPath("$.customer.givenName") { value("John") }
                jsonPath("$.customer.surname") { value("Doe") }
            }

        verify(invoiceService, times(1)).getInvoice(1)
    }

    @Test
    fun `should add a new invoice`() {
        whenever(
            invoiceService.saveInvoice(any()),
        ).thenReturn(
            Invoice(
                id = 3,
                status = InvoiceStatus.OPEN,
                creationDate = OffsetDateTime.now(),
                dueDate = LocalDate.now(),
                invoiceNumber = "INV-003",
                quantity = BigDecimal(15),
                priceNet = BigDecimal(150),
                priceGross = BigDecimal(178.5),
                customer =
                    Customer(
                        id = 1,
                        givenname = "John",
                        surname = "Doe",
                    ),
            ),
        )

        mockMvc.post("/invoices") {
            contentType = MediaType.APPLICATION_JSON
            content =
                """
                {
                    "dueDate": "${LocalDate.now()}",
                    "invoiceNumber": "INV-003",
                    "quantity": 15,
                    "priceNet": 150,
                    "priceGross": 178.5,
                    "customer": {
                        "givenName": "John",
                        "surname": "Doe"
                    }
                }
                """.trimIndent()
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.id") { value(3) }
            jsonPath("$.dueDate") { value("${LocalDate.now()}") }
            jsonPath("$.invoiceNumber") { value("INV-003") }
            jsonPath("$.quantity") { value("15") }
            jsonPath("$.priceNet") { value("150") }
            jsonPath("$.priceGross") { value("178.5") }
            jsonPath("$.customer.givenName") { value("John") }
            jsonPath("$.customer.surname") { value("Doe") }
        }

        verify(invoiceService, times(1)).saveInvoice(
            argThat {
                id == null &&
                    status == null &&
                    invoiceNumber == "INV-003" &&
                    quantity?.toFloat() == 15f &&
                    priceNet?.toFloat() == 150f &&
                    priceGross?.toFloat() == 178.5f
            },
        )
    }

    @Test
    fun `should soft-delete an invoice by id`() {
        doNothing().whenever(invoiceRepository).softDeleteById(1)

        mockMvc.delete("/invoices/1")
            .andExpect {
                status { isAccepted() }
            }

        verify(invoiceRepository, times(1)).softDeleteById(1)
    }

    @Test
    fun `should mark invoice as paid`() {
        // Arrange
        val invoice =
            Invoice(
                id = 1,
                status = InvoiceStatus.OPEN,
                creationDate = OffsetDateTime.now(),
                dueDate = LocalDate.now(),
                invoiceNumber = "INV-001",
                quantity = BigDecimal(10),
                priceNet = BigDecimal(100),
                priceGross = BigDecimal(119),
                customer =
                    Customer(
                        id = 1,
                        givenname = "John",
                        surname = "Doe",
                    ),
            )

        val paidInvoice = invoice.apply { status = InvoiceStatus.PAID }

        whenever(invoiceService.pay(1)).thenReturn(paidInvoice)

        // Act & Assert
        mockMvc.patch("/invoices/1/pay") {
            contentType = MediaType.APPLICATION_JSON
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.id") { value(1) }
            jsonPath("$.status") { value("PAID") }
        }

        verify(invoiceService, times(1)).pay(1)
    }
}

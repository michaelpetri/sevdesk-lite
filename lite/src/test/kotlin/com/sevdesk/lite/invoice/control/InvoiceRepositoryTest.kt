package com.sevdesk.lite.invoice.control

import com.sevdesk.lite.invoice.entity.Invoice
import com.sevdesk.lite.invoice.value.InvoiceStatus
import io.kotlintest.shouldBe
import io.kotlintest.shouldNotBe
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.annotation.DirtiesContext
import java.math.BigDecimal
import java.sql.Date
import java.sql.Timestamp
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class InvoiceIntegrationTest(
    @Autowired val db: JdbcTemplate,
    @Autowired val invoices: InvoiceRepository,
) {
    @Test
    fun `should save invoice to database`() {
        val savedInvoice =
            invoices.save(
                Invoice(
                    status = InvoiceStatus.OPEN,
                    creationDate = OffsetDateTime.parse("2025-03-03T13:37:00+02:00"),
                    dueDate = LocalDate.parse("2025-03-10"),
                    invoiceNumber = "INV-004",
                    quantity = BigDecimal(5),
                    priceNet = BigDecimal(50),
                    priceGross = BigDecimal(59.5),
                ),
            )

        savedInvoice.id shouldNotBe null

        val row = db.queryForMap("SELECT * FROM INVOICES WHERE id = ?", savedInvoice.id)
        row["status"] shouldBe InvoiceStatus.OPEN.name
        row["creation_date"] shouldBe Timestamp.from(savedInvoice.creationDate!!.toInstant())
        row["due_date"] shouldBe Date.valueOf(savedInvoice.dueDate!!)
        row["invoice_number"] shouldBe savedInvoice.invoiceNumber!!
        row["quantity"] shouldBe savedInvoice.quantity!!.toFloat()
        row["price_net"] shouldBe savedInvoice.priceNet!!.toFloat()
        row["price_gross"] shouldBe savedInvoice.priceGross!!.toFloat()
    }

    @Test
    fun `should find invoice by id`() {
        val invoiceId =
            db.update(
                """
            INSERT INTO INVOICES (status, creation_date, due_date, invoice_number, quantity, price_net, price_gross)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """,
                InvoiceStatus.OPEN.name,
                Timestamp.valueOf("2025-03-03 13:37:00"),
                Date.valueOf(LocalDate.parse("2025-03-10")),
                "INV-005",
                BigDecimal(10),
                BigDecimal(100),
                BigDecimal(119),
            )

        val foundInvoice = invoices.findById(invoiceId.toLong()).get()

        foundInvoice.status shouldBe InvoiceStatus.OPEN
        foundInvoice.invoiceNumber shouldBe "INV-005"
        foundInvoice.quantity?.toFloat() shouldBe 10f
        foundInvoice.priceNet?.toFloat() shouldBe 100f
        foundInvoice.priceGross?.toFloat() shouldBe 119f
        foundInvoice.creationDate!!.toLocalDateTime() shouldBe LocalDateTime.parse("2025-03-03T13:37:00")
        foundInvoice.dueDate shouldBe LocalDate.parse("2025-03-10")
    }

    @Test
    fun `should find all invoices`() {
        db.update(
            """
            INSERT INTO INVOICES (status, creation_date, due_date, invoice_number, quantity, price_net, price_gross)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """,
            InvoiceStatus.OPEN.name,
            Timestamp.valueOf("2025-03-03 13:37:00"),
            Date.valueOf(LocalDate.parse("2025-03-10")),
            "INV-006",
            BigDecimal(10),
            BigDecimal(100),
            BigDecimal(119),
        )
        db.update(
            """
            INSERT INTO INVOICES (status, creation_date, due_date, invoice_number, quantity, price_net, price_gross)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """,
            InvoiceStatus.OPEN.name,
            Timestamp.valueOf("2025-03-03 13:37:00"),
            Date.valueOf(LocalDate.parse("2025-03-10")),
            "INV-007",
            BigDecimal(10),
            BigDecimal(100),
            BigDecimal(119),
        )

        val foundInvoices = invoices.findAll()

        foundInvoices.count() shouldBe 2
    }

    @Test
    fun `should not find soft-deleted invoices`() {
        db.update(
            """
            INSERT INTO INVOICES (status, creation_date, due_date, invoice_number, quantity, price_net, price_gross)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """,
            InvoiceStatus.OPEN.name,
            Timestamp.valueOf("2025-03-03 13:37:00"),
            Date.valueOf(LocalDate.parse("2025-03-10")),
            "INV-008",
            BigDecimal(10),
            BigDecimal(100),
            BigDecimal(119),
        )
        db.update(
            """
            INSERT INTO INVOICES (status, creation_date, due_date, invoice_number, quantity, price_net, price_gross, is_deleted)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """,
            InvoiceStatus.OPEN.name,
            Timestamp.valueOf("2025-03-03 13:37:00"),
            Date.valueOf(LocalDate.parse("2025-03-10")),
            "INV-009",
            BigDecimal(10),
            BigDecimal(100),
            BigDecimal(119),
            true,
        )

        val foundInvoices = invoices.findAll()

        foundInvoices.count() shouldBe 1
    }

    @Test
    fun `should soft delete invoice in database`() {
        val invoiceId =
            db.update(
                """
            INSERT INTO INVOICES (
                status, creation_date, due_date, invoice_number, quantity, price_net, price_gross
            ) VALUES (?, ?, ?, ?, ?, ?, ?)
            """,
                InvoiceStatus.OPEN.name,
                Timestamp.valueOf("2025-03-03 13:37:00"),
                Date.valueOf(LocalDate.parse("2025-03-10")),
                "INV-010",
                BigDecimal(10),
                BigDecimal(100),
                BigDecimal(119),
            )

        invoices.softDeleteById(invoiceId.toLong())

        val row = db.queryForMap("SELECT * FROM INVOICES WHERE id = ?", invoiceId)
        row["is_deleted"] shouldBe true
    }
}

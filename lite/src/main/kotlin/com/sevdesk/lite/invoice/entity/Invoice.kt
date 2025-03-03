package com.sevdesk.lite.invoice.entity

import com.sevdesk.lite.invoice.value.InvoiceStatus
import org.hibernate.annotations.SQLDelete
import org.hibernate.annotations.Where
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime
import javax.persistence.CascadeType
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.EnumType
import javax.persistence.Enumerated
import javax.persistence.GeneratedValue
import javax.persistence.GenerationType
import javax.persistence.Id
import javax.persistence.ManyToOne
import javax.persistence.Table

@Entity
@Table(name = "INVOICES")
@SQLDelete(sql = "UPDATE INVOICES SET is_deleted = true WHERE id=?")
@Where(clause = "is_deleted=false")
class Invoice(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    var id: Long? = null,
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    var status: InvoiceStatus? = null,
    @Column(name = "creation_date")
    var creationDate: OffsetDateTime? = null,
    @Column(name = "due_date")
    var dueDate: LocalDate? = null,
    @Column(name = "invoice_number")
    var invoiceNumber: String? = null,
    @Column(name = "quantity")
    var quantity: BigDecimal? = null,
    @Column(name = "price_net")
    var priceNet: BigDecimal? = null,
    @Column(name = "price_gross")
    var priceGross: BigDecimal? = null,
    @ManyToOne(cascade = [CascadeType.ALL])
    var customer: Customer? = null,
    @Column(name = "is_deleted", nullable = false)
    private var isDeleted: Boolean = false,
)

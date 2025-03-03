package com.sevdesk.lite.invoice.control

import com.sevdesk.lite.invoice.entity.Invoice
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository

interface InvoiceRepository : CrudRepository<Invoice, Long> {
    @Query("SELECT e FROM #{#entityName} e WHERE e.isDeleted =false")
    override fun findAll(): Iterable<Invoice>

    @Modifying
    @Query("UPDATE #{#entityName} e SET e.isDeleted=true WHERE e.id=?1")
    fun softDeleteById(id: Long): Unit
}

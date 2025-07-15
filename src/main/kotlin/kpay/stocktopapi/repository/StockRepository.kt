package kpay.stocktopapi.repository

import kpay.stocktopapi.entity.Stock
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface StockRepository : JpaRepository<Stock, UUID> {
    fun findAllByCodeIn(code: List<String>): List<Stock>
}

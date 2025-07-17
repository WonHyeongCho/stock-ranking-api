package kpay.stocktopapi.test

import kpay.stocktopapi.entity.Stock
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.util.UUID

interface StockTestRepository : JpaRepository<Stock, UUID> {
    @Query(
        """
            select s from Stock s
            join fetch s.dailyInfos sd
        """,
    )
    fun findAllStocks(): List<Stock>
}

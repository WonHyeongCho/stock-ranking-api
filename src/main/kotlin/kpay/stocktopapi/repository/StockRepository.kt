package kpay.stocktopapi.repository

import kpay.stocktopapi.entity.Stock
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDate
import java.util.UUID

interface StockRepository : JpaRepository<Stock, UUID> {
    @Query(
        """
            select s from Stock s
            join fetch s.dailyInfos sd
            where s.code in :codes
            and sd.tradeDate between :startDate and :endDate
        """,
    )
    fun findStocksWithDailyInfoBetween(
        @Param("codes") codes: List<String>,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate,
    ): List<Stock>
}

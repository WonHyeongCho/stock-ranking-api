package kpay.stocktopapi.test

import kpay.stocktopapi.entity.Stock
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface StockTestRepository : JpaRepository<Stock, UUID>

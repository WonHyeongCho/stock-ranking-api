package kpay.stocktopapi.repository

import kpay.stocktopapi.entity.Stock
import org.springframework.data.jpa.repository.JpaRepository

interface StockRepository : JpaRepository<Stock, String> {
}
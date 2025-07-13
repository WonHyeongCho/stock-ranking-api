package kpay.stocktopapi.domain

import kpay.stocktopapi.dto.StockDto
import kpay.stocktopapi.dto.StockTopQueryRequest
import kpay.stocktopapi.dto.StockTopQueryResponse
import kpay.stocktopapi.dto.common.PageResponse
import kpay.stocktopapi.enum.TopTags
import kpay.stocktopapi.service.StockService
import kpay.stocktopapi.service.StockTodayViewService
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class StockRankingService(
    private val stockService: StockService,
    private val stockTodayViewService: StockTodayViewService,
) {
    fun getTopStocksByTag(request: StockTopQueryRequest): PageResponse<StockTopQueryResponse> =
        when (request.tag) {
            TopTags.POPULAR -> getPopularStocks(request)
            TopTags.RISING -> TODO()
            TopTags.FALLING -> TODO()
            TopTags.VOLUME -> TODO()
        }

    private fun getPopularStocks(request: StockTopQueryRequest): PageResponse<StockTopQueryResponse> {
        val popularStocks = stockTodayViewService.getTopStockTodayView(request.toStockTodayViewFindParam())
        val stockIds = popularStocks.map { it.stockId }.toList()
        val stocks = stockService.getStocksForRanking(stockIds)
        val stockTopQueryResponses = stocks.map { convertToStockTopQueryResponse(it) }
        // TODO - 확장함수로 빼서 PageResponse 로 변경하도록 수정
        return PageResponse(
            page = popularStocks.number + 1,
            size = popularStocks.size,
            total = popularStocks.totalElements,
            totalPages = popularStocks.totalPages,
            content = stockTopQueryResponses,
        )
    }

    private fun convertToStockTopQueryResponse(stock: StockDto): StockTopQueryResponse {
        val yesterdayPrice =
            stock.dailyInfos
                .firstOrNull {
                    it.tradeDate == LocalDate.now().minusDays(1)
                }?.price
        val todayPrice =
            stock.dailyInfos
                .firstOrNull {
                    it.tradeDate == LocalDate.now()
                }?.price ?: 0.0
        // TODO - 둘다 Null 일경우에 대한 처리, 1. 전날 가격이 없을 수 있음 -> 최초가???, 오늘 가격이 없는 경우 시작 안했으므로 0.0
        val changeRate =
            yesterdayPrice?.let { yesterday ->
                if (todayPrice != 0.0) {
                    ((todayPrice - yesterday) / yesterday) * 100
                } else {
                    null
                }
            } ?: 0.0
        return StockTopQueryResponse.from(stock, todayPrice, changeRate)
    }
}

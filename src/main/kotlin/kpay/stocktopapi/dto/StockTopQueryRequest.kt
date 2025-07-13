package kpay.stocktopapi.dto

import kpay.stocktopapi.dto.common.PageRequest
import kpay.stocktopapi.enum.TopTags

data class StockTopQueryRequest(
    val tag: TopTags,
    override val page: Int = 1,
    override val size: Int = 10,
) : PageRequest {
    fun toStockTodayViewFindParam(): StockTodayViewFindParam =
        StockTodayViewFindParam(
            page = page,
            size = size,
        )
}

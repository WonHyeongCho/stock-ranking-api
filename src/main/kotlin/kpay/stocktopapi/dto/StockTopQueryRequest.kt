package kpay.stocktopapi.dto

import kpay.stocktopapi.dto.common.PageRequest
import kpay.stocktopapi.enum.TopTags

data class StockTopQueryRequest(
    val tag: TopTags,
    override val page: Int,
    override val size: Int,
) : PageRequest

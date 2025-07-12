package kpay.stocktopapi.dto

import kpay.stocktopapi.enum.TopTags

data class StockTopQueryRequest (
    val tag: TopTags,
)
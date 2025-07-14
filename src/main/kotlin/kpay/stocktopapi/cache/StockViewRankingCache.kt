package kpay.stocktopapi.cache

import org.springframework.stereotype.Component

@Component
class StockViewRankingCache : AbstractRankingCache<String, Int>()

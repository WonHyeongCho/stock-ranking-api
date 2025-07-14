package kpay.stocktopapi.cache

import org.springframework.stereotype.Component

@Component
class StockChangeRateRankingCache : AbstractRankingCache<String, Double>()

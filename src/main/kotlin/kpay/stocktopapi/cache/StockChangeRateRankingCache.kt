package kpay.stocktopapi.cache

import kpay.stocktopapi.cache.data.StockChangeRate
import org.springframework.stereotype.Component

@Component
class StockChangeRateRankingCache : PageableRankingCache<String, Double, StockChangeRate>()

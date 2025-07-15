package kpay.stocktopapi.cache

import kpay.stocktopapi.cache.data.StockView
import org.springframework.stereotype.Component

@Component
class StockViewRankingCache : PageableRankingCache<String, Int, StockView>()

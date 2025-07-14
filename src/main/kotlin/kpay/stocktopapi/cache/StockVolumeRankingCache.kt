package kpay.stocktopapi.cache

import org.springframework.stereotype.Component

@Component
class StockVolumeRankingCache : AbstractRankingCache<String, Int>()

package kpay.stocktopapi.cache

import kpay.stocktopapi.cache.data.StockVolume
import org.springframework.stereotype.Component

@Component
class StockVolumeRankingCache : PageableRankingCache<String, Int, StockVolume>()

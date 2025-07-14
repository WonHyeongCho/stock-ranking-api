package kpay.stocktopapi.cache

import org.springframework.stereotype.Component
import java.util.UUID

@Component
class StockViewRankingCache : AbstractRankingCache<UUID, Int>()

package kpay.stocktopapi.cache

import org.springframework.stereotype.Component
import java.util.UUID

@Component
class StockChangeRateRankingCache : AbstractRankingCache<UUID, Double>()

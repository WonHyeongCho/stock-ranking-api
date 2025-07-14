package kpay.stocktopapi.cache

import kpay.stocktopapi.dto.common.PageRequest
import kpay.stocktopapi.dto.common.PageResponse

interface RankingCache<K, V : Comparable<V>> {
    fun update(
        key: K,
        newValue: V,
    )

    fun getValue(key: K): V?

    fun getPage(request: PageRequest): PageResponse<Pair<K, V>>

    fun reset()
}

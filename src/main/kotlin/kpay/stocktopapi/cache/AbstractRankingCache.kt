package kpay.stocktopapi.cache

import kpay.stocktopapi.dto.common.PageRequest
import kpay.stocktopapi.dto.common.PageResponse
import org.springframework.data.domain.Sort
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentSkipListMap
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

abstract class AbstractRankingCache<K, V : Comparable<V>>(
    private val defaultOrder: Sort.Direction = Sort.Direction.DESC,
) : RankingCache<K, V> {
    private val valueMap: MutableMap<K, V> = ConcurrentHashMap()

    private val rankingMap: ConcurrentSkipListMap<V, MutableSet<K>> =
        if (defaultOrder == Sort.Direction.DESC) {
            ConcurrentSkipListMap(reverseOrder())
        } else {
            ConcurrentSkipListMap()
        }

    private val lock = ReentrantReadWriteLock()

    override fun update(
        key: K,
        newValue: V,
    ) {
        lock.write {
            val oldValue = valueMap[key]
            if (oldValue != null) {
                rankingMap[oldValue]?.remove(key)
                if (rankingMap[oldValue]?.isEmpty() == true) {
                    rankingMap.remove(oldValue)
                }
            }

            valueMap[key] = newValue
            rankingMap.computeIfAbsent(newValue) { mutableSetOf() }.add(key)
        }
    }

    override fun getValue(key: K): V? = valueMap[key]

    override fun getPage(request: PageRequest): PageResponse<Pair<K, V>> {
        val offset = (request.page - 1) * request.size
        val result = mutableListOf<Pair<K, V>>()

        val total = valueMap.size
        val totalPages = if (total == 0) 1 else (total + request.size - 1) / request.size

        lock.read {
            val entrySequence =
                if (request.order == defaultOrder) {
                    rankingMap.entries
                } else {
                    rankingMap.entries.reversed()
                }

            var skipped = 0
            for ((value, keys) in entrySequence) {
                for (key in keys.sortedBy { it.toString() }) {
                    if (skipped++ < offset) continue
                    result.add(key to value)
                    if (result.size == request.size) break
                }
                if (result.size == request.size) break
            }
        }

        return PageResponse(
            page = request.page,
            size = request.size,
            total = total.toLong(),
            totalPages = totalPages,
            content = result,
        )
    }

    override fun reset() {
        lock.write {
            valueMap.clear()
            rankingMap.clear()
        }
    }
}

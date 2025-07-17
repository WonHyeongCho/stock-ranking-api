package kpay.stocktopapi.cache

import kpay.stocktopapi.cache.core.RankingCache
import kpay.stocktopapi.cache.core.RankingValue
import kpay.stocktopapi.dto.common.PageRequest
import kpay.stocktopapi.dto.common.PageResponse
import org.springframework.data.domain.Sort
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentSkipListMap
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

/**
 * 랭킹 기반 캐시를 구현한 추상 클래스.
 *
 * - 주어진 정렬 기준 값(R)을 기준으로 키(K)에 대응하는 값(V: RankingValue<R>)들을 정렬하고 관리한다.
 * - 내부적으로 valueMap과 rankingMap 두 구조를 활용하여 빠른 접근과 정렬 조회를 동시에 지원한다.
 * - 동시성을 고려하여 ReentrantReadWriteLock을 사용하며, 읽기와 쓰기를 명확히 구분한다.
 *
 * @param K 캐시에 저장될 엔트리의 키 타입 (예: 종목 코드)
 * @param R 정렬 기준이 되는 값의 타입 (예: Double, Int 등)
 * @param V 정렬 기준 값을 포함하는 랭킹 값 (예: 조회수, 등락률 등)
 * @param defaultOrder 기본 정렬 방향 (ASC or DESC)
 */
abstract class PageableRankingCache<K, R : Comparable<R>, V : RankingValue<R>>(
    private val defaultOrder: Sort.Direction = Sort.Direction.DESC,
) : RankingCache<K, R, V> {
    private val lock = ReentrantReadWriteLock()
    private val valueMap = ConcurrentHashMap<K, V>()
    private val rankingMap =
        if (defaultOrder == Sort.Direction.DESC) {
            ConcurrentSkipListMap<R, MutableSet<K>>(reverseOrder())
        } else {
            ConcurrentSkipListMap()
        }

    /**
     * 새로운 값을 업데이트함
     * - 기존 값이 있으면 rankingMap에서 제거 후 새로운 값으로 갱신
     * - valueMap과 rankingMap 모두 동기화해서 관리
     */
    override fun update(
        key: K,
        newValue: V,
    ) {
        lock.write {
            removeOldRankingEntry(key)
            addNewRankingEntry(key, newValue)
        }
    }

    /**
     * 기존 랭킹 항목을 제거한다.
     */
    private fun removeOldRankingEntry(key: K) {
        val oldValue = valueMap[key]?.getSortValue() ?: return

        val keysAtRank = rankingMap[oldValue] ?: return
        keysAtRank.remove(key)

        if (keysAtRank.isEmpty()) {
            rankingMap.remove(oldValue)
        }
    }

    /**
     * 새로운 랭킹 항목을 추가한다.
     */
    private fun addNewRankingEntry(
        key: K,
        value: V,
    ) {
        val sortValue = value.getSortValue()
        valueMap[key] = value
        rankingMap.computeIfAbsent(sortValue) { mutableSetOf() }.add(key)
    }

    /**
     * 특정 key에 대한 값을 가져옴
     */
    override fun getValue(key: K): V? = valueMap[key]

    /**
     * 요청된 페이지에 해당하는 정렬된 결과를 반환
     *
     * @param request 페이지 요청 정보 (page, size, sort order 등)
     * @return 페이징 응답 결과: Pair(key, value) 리스트
     */
    override fun getPage(request: PageRequest): PageResponse<Pair<K, V>> {
        val paginationInfo = calculatePaginationInfo(request)
        val content = extractPageContent(request, paginationInfo.offset)

        return PageResponse(
            page = request.page,
            size = request.size,
            total = paginationInfo.total,
            totalPages = paginationInfo.totalPages,
            content = content,
        )
    }

    /**
     * 페이지네이션 정보를 계산한다.
     */
    private fun calculatePaginationInfo(request: PageRequest): PaginationInfo {
        val total = valueMap.size
        val offset = (request.page - 1) * request.size
        val totalPages = if (total == 0) 1 else (total + request.size - 1) / request.size

        return PaginationInfo(
            total = total.toLong(),
            offset = offset,
            totalPages = totalPages,
        )
    }

    /**
     * 요청된 페이지의 컨텐츠를 추출한다.
     */
    private fun extractPageContent(
        request: PageRequest,
        offset: Int,
    ): List<Pair<K, V>> {
        val result = mutableListOf<Pair<K, V>>()

        lock.read {
            val sortedEntries = getSortedEntries(request.order)
            collectPageItems(sortedEntries, offset, request.size, result)
        }

        return result
    }

    /**
     * 정렬 순서에 따라 적절한 엔트리 시퀀스를 반환한다.
     */
    private fun getSortedEntries(order: Sort.Direction): Sequence<Map.Entry<R, MutableSet<K>>> =
        if (order == defaultOrder) {
            rankingMap.entries.asSequence()
        } else {
            rankingMap.entries.reversed().asSequence()
        }

    /**
     * 페이지 아이템들을 수집한다.
     */
    private fun collectPageItems(
        sortedEntries: Sequence<Map.Entry<R, MutableSet<K>>>,
        offset: Int,
        pageSize: Int,
        result: MutableList<Pair<K, V>>,
    ) {
        var currentIndex = 0

        for ((_, keys) in sortedEntries) {
            for (key in keys.sortedBy { it.toString() }) {
                if (currentIndex >= offset) {
                    valueMap[key]?.let { value ->
                        result.add(key to value)
                        if (result.size >= pageSize) return
                    }
                }
                currentIndex++
            }
        }
    }

    override fun reset() {
        lock.write {
            valueMap.clear()
            rankingMap.clear()
        }
    }

    /**
     * 페이지네이션 계산 결과를 담는 데이터 클래스
     */
    private data class PaginationInfo(
        val total: Long,
        val offset: Int,
        val totalPages: Int,
    )
}

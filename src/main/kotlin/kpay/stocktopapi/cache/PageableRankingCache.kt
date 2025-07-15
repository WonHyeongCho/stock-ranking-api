package kpay.stocktopapi.cache

import kpay.stocktopapi.cache.data.RankingValue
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
) {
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
    fun update(
        key: K,
        value: V,
    ) {
        lock.write {
            val oldValue = valueMap[key]?.getSortValue()
            if (oldValue != null) {
                rankingMap[oldValue]?.remove(key)
                if (rankingMap[oldValue]?.isEmpty() == true) {
                    rankingMap.remove(oldValue)
                }
            }

            val sortValue = value.getSortValue()
            valueMap[key] = value
            rankingMap.computeIfAbsent(sortValue) { mutableSetOf() }.add(key)
        }
    }

    /**
     * 특정 key에 대한 값을 가져옴
     * - 불변 객체를 저장하고 있으므로 복사 없이 그대로 반환해도 무방
     */
    fun getValue(key: K): V? =
        lock.read {
            valueMap[key]
        }

    /**
     * 요청된 페이지에 해당하는 정렬된 결과를 반환
     *
     * @param request 페이지 요청 정보 (page, size, sort order 등)
     * @return 페이징 응답 결과: Pair(key, value) 리스트
     */
    fun getPage(request: PageRequest): PageResponse<Pair<K, V>> {
        val offset = (request.page - 1) * request.size
        val total = valueMap.size
        val totalPages = if (total == 0) 1 else (total + request.size - 1) / request.size
        val result = mutableListOf<Pair<K, V>>()

        lock.read {
            val entrySequence =
                if (request.order == defaultOrder) {
                    rankingMap.entries
                } else {
                    rankingMap.entries.reversed()
                }

            var index = 0
            for ((_, keys) in entrySequence) {
                for (key in keys.sortedBy { it.toString() }) {
                    if (index++ < offset) continue
                    valueMap[key]?.let { result.add(key to it) }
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

    /**
     * 캐시를 초기화하고 모든 데이터를 제거
     */
    fun reset() {
        lock.write {
            valueMap.clear()
            rankingMap.clear()
        }
    }
}

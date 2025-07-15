package kpay.stocktopapi.cache

import kpay.stocktopapi.cache.data.RankingValue
import kpay.stocktopapi.dto.common.PageRequest
import kpay.stocktopapi.dto.common.PageResponse

/**
 * 실시간 랭킹 데이터를 캐시로 관리하기 위한 추상 인터페이스.
 *
 * @param K 랭킹 항목을 식별하기 위한 키 타입 (예: 종목 코드, UUID 등)
 * @param R 랭킹 기준이 되는 값의 타입 (예: 조회수(Int), 등락률(Double) 등)
 * @param V 랭킹 대상 값을 감싼 데이터 클래스, CacheData<R>를 구현해야 함
 */
interface RankingCache<K, R : Comparable<R>, V : RankingValue<R>> {
    /**
     * 캐시에 특정 키에 대한 랭킹 데이터를 갱신한다.
     *
     * @param key 캐시에 저장할 대상의 식별자
     * @param newValue 랭킹 기준 값을 포함한 데이터 객체
     */
    fun update(
        key: K,
        newValue: R,
    )

    /**
     * 주어진 키에 해당하는 랭킹 데이터를 조회한다.
     *
     * @param key 조회할 대상의 식별자
     * @return 해당 키에 대한 데이터가 존재하면 반환, 없으면 null
     */
    fun getValue(key: K): V?

    /**
     * 현재 캐시에 저장된 랭킹 데이터를 페이징 형태로 조회한다.
     *
     * @param request 페이지 번호, 크기, 정렬 방향을 포함한 요청 정보
     * @return 요청 기준에 맞는 랭킹 결과를 PageResponse 형태로 반환
     */
    fun getPage(request: PageRequest): PageResponse<Pair<K, V>>

    /**
     * 모든 캐시 데이터를 초기화한다. (랭킹 초기화 등 용도)
     */
    fun reset()
}

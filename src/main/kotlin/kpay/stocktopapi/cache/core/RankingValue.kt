package kpay.stocktopapi.cache.core

/**
 * 랭킹 시스템에서 정렬 가능한 값을 나타내는 인터페이스.
 *
 * 주식 정보의 다양한 지표들(조회수, 거래량, 등락률 등)을 통합적으로 다루기 위한 공통 인터페이스로,
 * 각 구현체는 자신만의 정렬 기준 값을 제공한다.
 *
 * 이 인터페이스를 구현하는 클래스들은 다음과 같다:
 * - [kpay.stocktopapi.cache.data.StockView]: 주식 조회수 기반 랭킹
 * - [kpay.stocktopapi.cache.data.StockVolume]: 주식 거래량 기반 랭킹
 * - [kpay.stocktopapi.cache.data.StockChangeRate]: 주식 등락률 기반 랭킹
 *
 * @param T 정렬 기준이 되는 값의 타입 (반드시 Comparable을 구현해야 함)
 */
interface RankingValue<T : Comparable<T>> : Comparable<RankingValue<T>> {
    /**
     * 정렬에 사용될 기준 값을 반환한다.
     *
     * 각 구현체는 이 메소드를 통해 자신만의 정렬 기준을 정의한다.
     * 예를 들어:
     * - StockView의 경우 조회수를 반환
     * - StockVolume의 경우 거래량을 반환
     * - StockChangeRate의 경우 계산된 등락률을 반환
     *
     * @return 정렬 기준이 되는 값
     */
    fun getSortValue(): T

    /**
     * 다른 RankingValue와 비교하여 정렬 순서를 결정한다.
     *
     * 각 객체의 getSortValue() 결과를 비교하여 정렬 순서를 결정한다.
     * 이를 통해 PageableRankingCache에서 자동으로 정렬된 순서로 데이터를 관리할 수 있다.
     *
     * @param other 비교할 다른 RankingValue 객체
     * @return 비교 결과 (-1: 작음, 0: 같음, 1: 큼)
     */
    override fun compareTo(other: RankingValue<T>): Int = this.getSortValue().compareTo(other.getSortValue())
}

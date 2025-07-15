package kpay.stocktopapi.cache.data

interface RankingValue<T : Comparable<T>> : Comparable<RankingValue<T>> {
    fun getSortValue(): T

    override fun compareTo(other: RankingValue<T>): Int = this.getSortValue().compareTo(other.getSortValue())
}

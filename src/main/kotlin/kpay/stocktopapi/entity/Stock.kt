package kpay.stocktopapi.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import kpay.stocktopapi.dto.StockCreateParam
import kpay.stocktopapi.dto.StockDto
import java.util.UUID

@Entity
@Table(name = "stocks")
class Stock(
    @Id
    var id: UUID = UUID.randomUUID(),
    var code: String = "",
    var name: String = "",
    @OneToMany(mappedBy = "stock", cascade = [CascadeType.ALL], orphanRemoval = true)
    var dailyInfos: MutableList<StockDailyInfo> = mutableListOf(),
) {
    companion object {
        fun from(param: StockCreateParam): Stock =
            Stock(
                code = param.code,
                name = param.name,
            ).apply {
                dailyInfos.addAll(param.dailyInfos.map { StockDailyInfo.from(it, this) })
            }
    }

    fun toDto(): StockDto =
        StockDto(
            id = id,
            code = code,
            name = name,
            dailyInfos = dailyInfos.map { it.toDto() },
        )
}

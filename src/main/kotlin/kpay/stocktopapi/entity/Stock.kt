package kpay.stocktopapi.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "stocks")
class Stock(
    @Id
    val id: UUID = UUID.randomUUID(),
    val code: String,
    val name: String,
)
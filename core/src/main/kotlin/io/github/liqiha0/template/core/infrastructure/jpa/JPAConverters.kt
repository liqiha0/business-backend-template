package io.github.liqiha0.template.core.infrastructure.jpa

import io.github.liqiha0.template.core.domain.shared.Money
import io.github.liqiha0.template.core.domain.shared.NonNegativeInt
import io.github.liqiha0.template.core.domain.shared.PositiveInt
import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter
import java.math.BigDecimal

@Converter(autoApply = true)
class PositiveIntConverter : AttributeConverter<PositiveInt?, Int?> {
    override fun convertToDatabaseColumn(attribute: PositiveInt?): Int? {
        return attribute?.value
    }

    override fun convertToEntityAttribute(dbData: Int?): PositiveInt? {
        return dbData?.let { PositiveInt(it) }
    }
}

@Converter(autoApply = true)
class NonNegativeIntConverter : AttributeConverter<NonNegativeInt?, Int?> {
    override fun convertToDatabaseColumn(attribute: NonNegativeInt?): Int? {
        return attribute?.value
    }

    override fun convertToEntityAttribute(dbData: Int?): NonNegativeInt? {
        return dbData?.let { NonNegativeInt(it) }
    }
}

@Converter(autoApply = true)
class MoneyConverter : AttributeConverter<Money?, BigDecimal?> {
    override fun convertToDatabaseColumn(attribute: Money?): BigDecimal? {
        return attribute?.value
    }

    override fun convertToEntityAttribute(dbData: BigDecimal?): Money? {
        return dbData?.let { Money(it) }
    }
}

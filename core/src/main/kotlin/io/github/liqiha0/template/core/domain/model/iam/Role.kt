package io.github.liqiha0.template.core.domain.model.iam

import io.github.liqiha0.template.core.domain.shared.AuditableAggregateRoot
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.annotations.UuidGenerator
import org.hibernate.type.SqlTypes
import java.util.*

@Entity
open class Role(
    displayName: String,
    @JdbcTypeCode(SqlTypes.JSON)
    @Schema(description = "权限", example = "[\"ADMINISTRATOR\"]")
    @Column(columnDefinition = "jsonb", nullable = false)
    var authority: Set<String>
) : AuditableAggregateRoot<Role>() {

    init {
        require(displayName.isNotBlank())
    }

    @Schema(description = "名称")
    @Column(nullable = false)
    var displayName = displayName
        set(value) {
            require(value.isNotBlank())
            field = value
        }

    @Id
    @Column(nullable = false)
    val id: UUID = UUID.randomUUID()
}

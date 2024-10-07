package io.github.liqiha0.template.core

import org.flywaydb.core.Flyway
import org.slf4j.LoggerFactory
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy
import org.springframework.stereotype.Component
import javax.sql.DataSource
import kotlin.reflect.KClass

private val logger = LoggerFactory.getLogger(DependencyBasedFlywayMigrationStrategy::class.java)

/**
 * 模块 history table 位于共享且可能非空的 schema，因此允许在非空 schema 中以 0 为 baseline；
 * 空 schema 仍正常从 V1 开始迁移。
 * 主 app Flyway 的 baseline 仍由传入的 Flyway（即 Boot 配置）负责。
 */
private const val MODULE_BASELINE_VERSION = "0"

@Component
class DependencyBasedFlywayMigrationStrategy(
    private val dataSource: DataSource,
    private val descriptors: List<ModuleFlywayDescriptor>
) : FlywayMigrationStrategy {


    override fun migrate(flyway: Flyway) {
        val sortedDescriptors = topologicalSort(descriptors)

        sortedDescriptors.forEach { descriptor ->
            val moduleName = descriptor::class.simpleName
            try {
                logger.info("为模块 {} 执行 Flyway 数据库迁移", moduleName)
                Flyway.configure()
                    .dataSource(dataSource)
                    .locations(descriptor.location)
                    .table("flyway_schema_history_${descriptor.historyTableSuffix}")
                    .baselineOnMigrate(true)
                    .baselineVersion(MODULE_BASELINE_VERSION)
                    .load()
                    .migrate()
            } catch (e: Exception) {
                logger.error("模块 {} 的数据库迁移失败", moduleName, e)
                throw IllegalStateException("模块 '$moduleName' 的数据库迁移执行失败。", e)
            }
        }

        flyway.migrate()
    }

    internal fun topologicalSort(descriptors: List<ModuleFlywayDescriptor>): List<ModuleFlywayDescriptor> {
        descriptors.groupBy { it::class }.filterValues { it.size > 1 }.keys.firstOrNull()?.let {
            throw IllegalStateException("检测到重复的模块迁移描述符类: ${it.simpleName}")
        }
        descriptors.groupBy { it.historyTableSuffix }.filterValues { it.size > 1 }.entries.firstOrNull()?.let {
            throw IllegalStateException(
                "模块迁移描述符 ${it.value.joinToString { descriptor -> descriptor::class.simpleName.orEmpty() }} " +
                    "使用了重复的 history table suffix '${it.key}'"
            )
        }

        val descriptorMap = descriptors.associateBy { it::class }
        val inDegree = descriptors.associate { it::class to 0 }.toMutableMap()
        val graph =
            descriptors.associate { it::class to mutableListOf<KClass<out ModuleFlywayDescriptor>>() }.toMutableMap()

        for (descriptor in descriptors) {
            for (dependency in descriptor.dependencies) {
                val dependents = graph[dependency] ?: throw IllegalStateException(
                    "模块迁移描述符 ${descriptor::class.simpleName} 缺少依赖 ${dependency.simpleName}"
                )
                dependents.add(descriptor::class)
                inDegree[descriptor::class] = inDegree.getOrDefault(descriptor::class, 0) + 1
            }
        }

        val queue = ArrayDeque(descriptors.filter { inDegree[it::class] == 0 }.map { it::class })
        val sortedList = mutableListOf<ModuleFlywayDescriptor>()

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            descriptorMap[current]?.let { sortedList.add(it) }

            graph[current]?.forEach { neighbor ->
                inDegree[neighbor] = inDegree.getOrDefault(neighbor, 0) - 1
                if (inDegree[neighbor] == 0) {
                    queue.add(neighbor)
                }
            }
        }

        if (sortedList.size != descriptors.size) {
            val cyclicDescriptors = descriptors
                .filter { inDegree.getValue(it::class) > 0 }
                .joinToString { it::class.simpleName.orEmpty() }
            throw IllegalStateException("模块迁移描述符检测到循环依赖: $cyclicDescriptors")
        }

        return sortedList
    }
}

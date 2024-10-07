package io.github.liqiha0.template.core.unit

import io.github.liqiha0.template.core.DependencyBasedFlywayMigrationStrategy
import io.github.liqiha0.template.core.ModuleFlywayDescriptor
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalStateException
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import javax.sql.DataSource
import kotlin.reflect.KClass

class DependencyBasedFlywayMigrationStrategyTest {
    private val strategy = DependencyBasedFlywayMigrationStrategy(mock(DataSource::class.java), emptyList())

    @Test
    fun `无依赖时保持输入顺序`() {
        val descriptors = listOf(ThirdDescriptor(), FirstDescriptor(), SecondDescriptor())

        assertThat(strategy.topologicalSort(descriptors)).containsExactlyElementsOf(descriptors)
    }

    @Test
    fun `按链式和分支依赖排序`() {
        val root = RootDescriptor()
        val left = LeftDescriptor()
        val right = RightDescriptor()
        val leaf = LeafDescriptor()

        assertThat(strategy.topologicalSort(listOf(leaf, right, left, root)))
            .containsExactly(root, right, left, leaf)
    }

    @Test
    fun `拒绝重复 descriptor 类`() {
        assertThatIllegalStateException()
            .isThrownBy { strategy.topologicalSort(listOf(FirstDescriptor(), FirstDescriptor())) }
            .withMessageContaining(FirstDescriptor::class.simpleName)
    }

    @Test
    fun `拒绝不同类使用相同 history table suffix`() {
        assertThatIllegalStateException()
            .isThrownBy { strategy.topologicalSort(listOf(SameSuffixDescriptorA(), SameSuffixDescriptorB())) }
            .withMessageContaining(SameSuffixDescriptorA::class.simpleName)
            .withMessageContaining(SameSuffixDescriptorB::class.simpleName)
    }

    @Test
    fun `缺失依赖时报告 dependent 和 dependency`() {
        assertThatIllegalStateException()
            .isThrownBy { strategy.topologicalSort(listOf(MissingDependencyDescriptor())) }
            .withMessageContaining(MissingDependencyDescriptor::class.simpleName)
            .withMessageContaining(RootDescriptor::class.simpleName)
    }

    @Test
    fun `循环依赖时报告循环中的 descriptor`() {
        assertThatIllegalStateException()
            .isThrownBy { strategy.topologicalSort(listOf(CycleDescriptorA(), CycleDescriptorB())) }
            .withMessageContaining(CycleDescriptorA::class.simpleName)
            .withMessageContaining(CycleDescriptorB::class.simpleName)
    }

    private abstract class TestDescriptor(
        override val historyTableSuffix: String,
        override val dependencies: Set<KClass<out ModuleFlywayDescriptor>> = emptySet(),
    ) : ModuleFlywayDescriptor {
        override val location = "unused"
    }

    private class FirstDescriptor : TestDescriptor("first")
    private class SecondDescriptor : TestDescriptor("second")
    private class ThirdDescriptor : TestDescriptor("third")
    private class RootDescriptor : TestDescriptor("root")
    private class LeftDescriptor : TestDescriptor("left", setOf(RootDescriptor::class))
    private class RightDescriptor : TestDescriptor("right", setOf(RootDescriptor::class))
    private class LeafDescriptor : TestDescriptor("leaf", setOf(LeftDescriptor::class, RightDescriptor::class))
    private class SameSuffixDescriptorA : TestDescriptor("same")
    private class SameSuffixDescriptorB : TestDescriptor("same")
    private class MissingDependencyDescriptor : TestDescriptor("missing", setOf(RootDescriptor::class))
    private class CycleDescriptorA : TestDescriptor("cycle_a", setOf(CycleDescriptorB::class))
    private class CycleDescriptorB : TestDescriptor("cycle_b", setOf(CycleDescriptorA::class))
}

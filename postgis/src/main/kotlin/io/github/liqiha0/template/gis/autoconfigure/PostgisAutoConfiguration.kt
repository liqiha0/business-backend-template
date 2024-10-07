package io.github.liqiha0.template.gis.autoconfigure

import io.github.liqiha0.template.gis.GisModuleFlywayDescriptor
import io.github.liqiha0.template.gis.infrastructure.config.GisSpringDocConfig
import io.github.liqiha0.template.gis.infrastructure.config.JacksonConfig
import org.locationtech.jts.geom.GeometryFactory
import org.locationtech.jts.geom.Point
import org.n52.jackson.datatype.jts.JtsModule
import org.springdoc.core.utils.SpringDocUtils
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean

@AutoConfiguration
class PostgisAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    fun gisModuleFlywayDescriptor(): GisModuleFlywayDescriptor = GisModuleFlywayDescriptor()

    @Bean
    @ConditionalOnClass(JtsModule::class, GeometryFactory::class)
    @ConditionalOnMissingBean
    fun jtsModule(): JtsModule = JacksonConfig().jtsModule()

    @Bean
    @ConditionalOnClass(SpringDocUtils::class, Point::class)
    @ConditionalOnMissingBean
    fun gisSpringDocConfig(): GisSpringDocConfig = GisSpringDocConfig()
}

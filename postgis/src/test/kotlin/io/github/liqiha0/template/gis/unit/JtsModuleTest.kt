package io.github.liqiha0.template.gis.unit

import io.github.liqiha0.template.gis.infrastructure.config.JacksonConfig
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.locationtech.jts.geom.Coordinate
import org.locationtech.jts.geom.GeometryFactory
import org.locationtech.jts.geom.Point
import org.locationtech.jts.geom.PrecisionModel
import tools.jackson.databind.json.JsonMapper

class JtsModuleTest {
    @Test
    fun `ObjectMapper 可按 GeoJSON 往返 Point 并恢复 SRID 4326`() {
        val mapper = JsonMapper.builder().addModule(JacksonConfig().jtsModule()).build()
        val point = GeometryFactory(PrecisionModel(), 4326)
            .createPoint(Coordinate(116.404, 39.915))

        val json = mapper.writeValueAsString(point)
        val restored = mapper.readValue(json, Point::class.java)

        assertThat(json).contains("\"type\":\"Point\"")
        assertThat(json).contains("\"coordinates\":[116.404,39.915]")
        assertThat(restored.x).isEqualTo(point.x)
        assertThat(restored.y).isEqualTo(point.y)
        assertThat(restored.srid).isEqualTo(4326)
    }
}

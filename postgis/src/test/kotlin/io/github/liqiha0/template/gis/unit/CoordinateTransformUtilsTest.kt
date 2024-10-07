package io.github.liqiha0.template.gis.unit

import io.github.liqiha0.template.gis.utils.CoordinateTransformUtils
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.within
import org.junit.jupiter.api.Test
import org.locationtech.jts.geom.Coordinate
import org.locationtech.jts.geom.GeometryFactory
import org.locationtech.jts.geom.PrecisionModel

class CoordinateTransformUtilsTest {
    @Test
    fun `境外坐标保持原 Point 和 SRID`() {
        val paris = GeometryFactory(PrecisionModel(), 3857)
            .createPoint(Coordinate(2.3522, 48.8566))

        assertThat(CoordinateTransformUtils.wgs84ToGcj02(paris)).isSameAs(paris)
        assertThat(CoordinateTransformUtils.gcj02ToWgs84(paris)).isSameAs(paris)
        assertThat(paris.srid).isEqualTo(3857)
    }

    @Test
    fun `国内 WGS84 与 GCJ02 转换方向和误差合理且输出 SRID 4326`() {
        val factory = GeometryFactory(PrecisionModel(), 4326)
        val wgs84 = factory.createPoint(Coordinate(116.397128, 39.916527))

        val gcj02 = CoordinateTransformUtils.wgs84ToGcj02(wgs84)
        val restored = CoordinateTransformUtils.gcj02ToWgs84(gcj02)

        assertThat(gcj02.x).isGreaterThan(wgs84.x)
        assertThat(gcj02.y).isGreaterThan(wgs84.y)
        assertThat(gcj02.x).isCloseTo(116.403372, within(0.0005))
        assertThat(gcj02.y).isCloseTo(39.917930, within(0.0005))
        assertThat(restored.x).isCloseTo(wgs84.x, within(0.0001))
        assertThat(restored.y).isCloseTo(wgs84.y, within(0.0001))
        assertThat(gcj02.srid).isEqualTo(4326)
        assertThat(restored.srid).isEqualTo(4326)
    }
}

package io.github.liqiha0.template.verification.integration

import io.github.liqiha0.template.testing.support.PostgresTestContainerConfiguration
import io.github.liqiha0.template.verification.application.VerificationService
import io.github.liqiha0.template.verification.domain.model.otp.OneTimePassword
import io.github.liqiha0.template.verification.domain.model.otp.OneTimePasswordRepository
import io.github.liqiha0.template.verification.domain.model.otp.VerificationChannel
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.SpringBootConfiguration
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.TestPropertySource
import java.time.ZonedDateTime
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit.SECONDS

@SpringBootTest(classes = [VerificationConcurrencyTestApplication::class])
@Import(PostgresTestContainerConfiguration::class)
@TestPropertySource(
    properties = [
        "spring.flyway.baseline-on-migrate=true",
        "spring.flyway.baseline-version=0",
    ]
)
class VerificationServiceConcurrencyIntegrationTest {
    @jakarta.annotation.Resource
    private lateinit var repository: OneTimePasswordRepository

    @jakarta.annotation.Resource
    private lateinit var service: VerificationService

    @Test
    fun `同一 OTP 的并发验证至多一个成功`() {
        repository.saveAndFlush(
            OneTimePassword(
                channel = CHANNEL,
                scene = SCENE,
                recipient = RECIPIENT,
                code = CODE,
                expiredAt = ZonedDateTime.now().plusMinutes(1),
            )
        )

        val ready = CountDownLatch(2)
        val start = CountDownLatch(1)
        Executors.newFixedThreadPool(2).use { executor ->
            val attempts = List(2) {
                executor.submit<Boolean> {
                    ready.countDown()
                    check(start.await(10, SECONDS))
                    service.verify(SCENE, CHANNEL, RECIPIENT, CODE)
                }
            }
            assertThat(ready.await(10, SECONDS)).isTrue()
            start.countDown()

            assertThat(attempts.count { it.get(10, SECONDS) }).isEqualTo(1)
        }
    }

    private companion object {
        val CHANNEL = VerificationChannel.EMAIL
        const val SCENE = "login"
        const val RECIPIENT = "user@example.com"
        const val CODE = "123456"
    }
}

@SpringBootConfiguration
@EnableAutoConfiguration
class VerificationConcurrencyTestApplication

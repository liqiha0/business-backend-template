package io.github.liqiha0.template.verification

import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.persistence.autoconfigure.EntityScan
import org.springframework.context.annotation.ComponentScan
import org.springframework.data.jpa.repository.config.EnableJpaRepositories

@AutoConfiguration
@ComponentScan
@EnableJpaRepositories
@EntityScan
class VerificationAutoConfiguration

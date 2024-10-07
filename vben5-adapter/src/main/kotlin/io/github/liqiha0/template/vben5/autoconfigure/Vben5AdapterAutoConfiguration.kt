package io.github.liqiha0.template.vben5.autoconfigure

import io.github.liqiha0.template.vben5.interfaces.response.Vben5ResponseWrapper
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.context.annotation.Import

@AutoConfiguration
@Import(Vben5ResponseWrapper::class)
class Vben5AdapterAutoConfiguration

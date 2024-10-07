package io.github.liqiha0.template.vben5.interfaces.controller

import io.github.liqiha0.template.core.application.PasswordLoginService
import io.github.liqiha0.template.core.application.RbacService
import io.github.liqiha0.template.core.domain.repository.PrincipalRepository
import io.github.liqiha0.template.core.infrastructure.config.SuperuserProperties
import io.github.liqiha0.template.vben5.interfaces.response.Vben5ResponseWrapper
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.http.MediaType
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.bind.annotation.RestController

class Vben5SystemControllerWebMvcTest {
    @Test
    fun `无效凭证仍返回 Vben5 业务失败响应`() {
        val loginService = Mockito.mock(PasswordLoginService::class.java)
        Mockito.`when`(loginService.login("missing", "bad", null)).thenThrow(BadCredentialsException("用户名或密码错误"))
        val controller = TestVben5SystemController(loginService, Mockito.mock(PrincipalRepository::class.java), Mockito.mock(RbacService::class.java))
        val mockMvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(Vben5ResponseWrapper()).build()
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content("""{"username":"missing","password":"bad"}"""))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").value(-1))
            .andExpect(jsonPath("$.message").value("用户名或密码错误"))
    }

    @RestController
    private class TestVben5SystemController(
        loginService: PasswordLoginService,
        principalRepository: PrincipalRepository,
        rbacService: RbacService,
    ) : Vben5SystemController(loginService, principalRepository, rbacService, SuperuserProperties())
}

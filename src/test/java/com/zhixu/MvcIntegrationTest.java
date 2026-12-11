package com.zhixu;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.nio.file.*;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext
class MvcIntegrationTest {
    static final Path DATA;
    static {
        try { DATA=Files.createTempDirectory("zhixu-mvc-test-"); }
        catch(Exception e) { throw new ExceptionInInitializerError(e); }
        System.setProperty("app.storage","file");System.setProperty("app.data",DATA.toString());
    }
    @DynamicPropertySource static void properties(DynamicPropertyRegistry registry) {
        registry.add("app.storage",()->"file"); registry.add("app.data",DATA::toString);
    }
    @Autowired MockMvc mvc;
    private MockHttpServletRequestBuilder local(MockHttpServletRequestBuilder request) {
        return request.header("Host","127.0.0.1:80");
    }
    @Test void mvcPreservesAuthenticationCsrfAndStaticResourceContracts() throws Exception {
        mvc.perform(local(get("/"))).andExpect(status().isOk()).andExpect(header().string("X-Frame-Options","DENY"));
        mvc.perform(local(get("/data/papers.vault"))).andExpect(status().isNotFound());
        mvc.perform(local(get("/api/papers"))).andExpect(status().isUnauthorized());
        mvc.perform(local(post("/api/setup")).contentType("text/plain").content("{}"))
                .andExpect(status().isUnsupportedMediaType());
        var setup=mvc.perform(local(post("/api/setup")).contentType("application/json")
                .content("{\"username\":\"mvc-user\",\"password\":\"Test-password-2026\"}"))
                .andExpect(status().isOk()).andReturn().getResponse();
        String cookie=setup.getHeader("Set-Cookie").split(";",2)[0];
        String csrf=Main.string(Json.object(Json.parse(setup.getContentAsString())),"csrf");
        mvc.perform(local(post("/api/customers")).header("Cookie",cookie).contentType("application/json").content("{\"name\":\"Customer\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(local(post("/api/customers")).header("Cookie",cookie).header("X-CSRF-Token",csrf)
                .contentType("application/json").content("{\"name\":\"Customer\"}"))
                .andExpect(status().isCreated());
        mvc.perform(local(get("/api/customers")).header("Cookie",cookie)).andExpect(status().isOk()).andExpect(jsonPath("$[0].name").value("Customer"));
    }
    @AfterAll static void clearProperties() { System.clearProperty("app.storage");System.clearProperty("app.data"); }
}

package com.voyagesaffaires;

import com.voyagesaffaires.auth.dto.RegisterCompanyRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ExtendWith(SpringExtension.class)
public class IntegrationAuthTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.sql.init.mode", () -> "always");
        registry.add("spring.sql.init.schema-locations", () -> "classpath:schema.sql");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
        registry.add("server.servlet.context-path", () -> "/api");
    }

    @Autowired
    MockMvc mockMvc;

    @Test
    void bootstrap_admin_then_login() throws Exception {
        String body = "{\n" +
                "  \"companyName\": \"BeeHive Entreprises\",\n" +
                "  \"domainActivity\": \"IT Consulting\",\n" +
                "  \"country\": \"FR\",\n" +
                "  \"username\": \"mradmin\",\n" +
                "  \"email\": \"mr.admin@exemple.com\",\n" +
                "  \"password\": \"Admin#2025\"\n" +
                "}";
        mockMvc.perform(post("/api/auth/bootstrap").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());

        String login = "{\n" +
                "  \"identifier\": \"mr.admin@exemple.com\",\n" +
                "  \"password\": \"Admin#2025\"\n" +
                "}";
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(login))
                .andExpect(status().isOk());
    }
}

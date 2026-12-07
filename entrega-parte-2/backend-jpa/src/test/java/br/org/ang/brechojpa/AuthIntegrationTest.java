package br.org.ang.brechojpa;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:auth_test;DB_CLOSE_DELAY=-1", "spring.jpa.hibernate.ddl-auto=create-drop", "app.admin.username=admin", "app.admin.password=Admin@12345"})
@AutoConfigureMockMvc
class AuthIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test void loginProtectsApiAndLogoutInvalidatesSession() throws Exception {
        mvc.perform(get("/api/clientes")).andExpect(status().isUnauthorized());
        var first = mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk()).andReturn();
        var session = (MockHttpSession) first.getRequest().getSession(false);
        var token = json.readTree(first.getResponse().getContentAsByteArray());
        mvc.perform(post("/api/auth/login").session(session)
                .header(token.get("headerName").asText(),token.get("token").asText())
                .param("username","admin").param("password","errada"))
                .andExpect(status().isUnauthorized());
        var login = mvc.perform(post("/api/auth/login").session(session)
                .header(token.get("headerName").asText(),token.get("token").asText())
                .param("username","admin").param("password","Admin@12345"))
                .andExpect(status().isNoContent()).andReturn();
        session = (MockHttpSession) login.getRequest().getSession(false);
        mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario").value("admin"));
        mvc.perform(get("/api/clientes").session(session)).andExpect(status().isOk());
        mvc.perform(post("/api/categorias").session(session).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Sem token\",\"descricao\":\"\"}"))
                .andExpect(status().isForbidden());
        var renewed = mvc.perform(get("/api/auth/csrf").session(session)).andExpect(status().isOk()).andReturn();
        token = json.readTree(renewed.getResponse().getContentAsByteArray());
        mvc.perform(post("/api/categorias").session(session)
                .header(token.get("headerName").asText(),token.get("token").asText())
                .contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"Com token\",\"descricao\":\"\"}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/auth/logout").session(session)
                .header(token.get("headerName").asText(),token.get("token").asText()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/clientes")).andExpect(status().isUnauthorized());
    }
}

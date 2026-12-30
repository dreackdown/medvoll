package dev.hugofaria.med.voll.api.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Deliberately not @Transactional: a transaction opened by the test would hide
 * a controller that reads a lazy entity outside a session.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DetalhamentoTest {

    @Autowired
    private MockMvc mvc;

    @ParameterizedTest
    @ValueSource(strings = {"/medico/999999999", "/paciente/999999999"})
    @DisplayName("Deveria devolver codigo http 404 quando o id nao existe")
    @WithMockUser
    void idInexistente(String url) throws Exception {
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }
}

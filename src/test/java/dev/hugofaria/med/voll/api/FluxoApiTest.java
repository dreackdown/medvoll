package dev.hugofaria.med.voll.api;

import dev.hugofaria.med.voll.api.domain.usuario.Usuario;
import dev.hugofaria.med.voll.api.domain.usuario.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Real HTTP contract, security chain and database, with no mocks. It pins the
 * current behaviour so that a framework upgrade cannot change it unnoticed.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FluxoApiTest {

    private static final String ENDERECO = """
            "endereco":{"logradouro":"Rua A","bairro":"Centro","cep":"70000000","cidade":"Brasilia","uf":"DF"}""";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UsuarioRepository usuarios;
    @Autowired
    private PasswordEncoder encoder;

    private String token;

    @BeforeEach
    void autenticar() throws Exception {
        usuarios.save(new Usuario(null, "fluxo@voll.med", encoder.encode("senha-teste")));
        var corpo = login("senha-teste").andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        token = corpo.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");
    }

    @Test
    @DisplayName("Login com senha errada devolve 401")
    void loginInvalido() throws Exception {
        login("errada").andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Rotas protegidas devolvem 403 sem token e a documentacao e publica")
    void rotasProtegidas() throws Exception {
        mvc.perform(get("/medico")).andExpect(status().isForbidden());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/consulta'].post").exists())
                .andExpect(jsonPath("$.components.securitySchemes['bearer-key'].scheme").value("bearer"));
    }

    @Test
    @DisplayName("Erros de validacao devolvem 400 com campo e mensagem")
    void validacao() throws Exception {
        enviar(post("/medico"), "{}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[?(@.campo == 'nome')].mensagem").value("Nome é obrigatório"));
        enviar(post("/medico"), "{invalido").andExpect(status().isBadRequest());
        enviar(get("/medico/999999999"), "").andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Cadastro, listagem, atualizacao e exclusao logica de medico")
    void medico() throws Exception {
        var id = cadastrarMedico();
        enviar(get("/medico"), "").andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nome").value("Medico"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.size").value(10));
        enviar(put("/medico"), "{\"id\":" + id + ",\"nome\":\"Novo\"}").andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Novo"))
                .andExpect(jsonPath("$.endereco.uf").value("DF"));
        enviar(delete("/medico/excluir/" + id), "").andExpect(status().isNoContent());
        enviar(get("/medico"), "").andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    @DisplayName("Agendamento e cancelamento de consulta com medico escolhido pela especialidade")
    void consulta() throws Exception {
        var medico = cadastrarMedico();
        var paciente = id(enviar(post("/paciente"), """
                {"nome":"Paciente","email":"paciente@voll.med","telefone":"61999999999","cpf":"000.000.000-00",%s}"""
                .formatted(ENDERECO)).andExpect(status().isCreated()));
        var segunda = LocalDate.now().plusDays(7).with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        var consulta = id(agendar(paciente, segunda + "T10:00:00").andExpect(status().isOk())
                .andExpect(jsonPath("$.idMedico").value(medico))
                .andExpect(jsonPath("$.data").value(segunda + "T10:00:00")));
        agendar(paciente, segunda.minusDays(1) + "T10:00:00").andExpect(status().isBadRequest())
                .andExpect(content().string("Consulta fora do horário de funcionamento da clínica"));
        enviar(delete("/consulta"), "{\"idConsulta\":" + consulta + ",\"motivo\":\"PACIENTE_DESISTIU\"}")
                .andExpect(status().isNoContent());
    }

    private int cadastrarMedico() throws Exception {
        return id(enviar(post("/medico"), """
                {"nome":"Medico","email":"medico@voll.med","telefone":"61999999999","crm":"123456","especialidade":"CARDIOLOGIA",%s}"""
                .formatted(ENDERECO)).andExpect(status().isCreated()).andExpect(header().exists("Location")));
    }

    private ResultActions agendar(int paciente, String data) throws Exception {
        return enviar(post("/consulta"), """
                {"idPaciente":%d,"data":"%s","especialidade":"CARDIOLOGIA"}""".formatted(paciente, data));
    }

    private ResultActions login(String senha) throws Exception {
        return mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"fluxo@voll.med\",\"senha\":\"" + senha + "\"}"));
    }

    private ResultActions enviar(MockHttpServletRequestBuilder requisicao, String corpo) throws Exception {
        return mvc.perform(requisicao.header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    private int id(ResultActions resposta) throws Exception {
        var corpo = resposta.andReturn().getResponse().getContentAsString();
        return Integer.parseInt(corpo.replaceAll("^\\{\"id\":(\\d+).*", "$1"));
    }
}

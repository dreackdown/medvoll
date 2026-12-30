package dev.hugofaria.med.voll.api.infra.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import dev.hugofaria.med.voll.api.domain.usuario.Usuario;
import dev.hugofaria.med.voll.api.domain.usuario.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.TimeZone;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SegurancaTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private UsuarioRepository usuarios;
    @Value("${api.security.token.secret}")
    private String segredo;

    private Usuario usuario;

    @BeforeEach
    void cadastrar() {
        usuario = usuarios.save(new Usuario(null, "seguranca@voll.med", "nao-usada"));
    }

    @Test
    @DisplayName("Token valido da acesso")
    void tokenValido() throws Exception {
        acessarCom("Bearer " + tokenService.gerarToken(usuario), 200);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Bearer lixo", "Bearer ", "Basic dXNlcjpzZW5oYQ=="})
    @DisplayName("Token malformado devolve 401")
    void tokenMalformado(String cabecalho) throws Exception {
        acessarCom(cabecalho, 401);
    }

    @Test
    @DisplayName("Token expirado devolve 401")
    void tokenExpirado() throws Exception {
        acessarCom("Bearer " + token(segredo, Instant.now().minusSeconds(60)), 401);
    }

    @Test
    @DisplayName("Token assinado com outro segredo devolve 401")
    void tokenForjado() throws Exception {
        acessarCom("Bearer " + token("outro-segredo-com-mais-de-32-caracteres", Instant.now().plusSeconds(60)), 401);
    }

    @Test
    @DisplayName("Token de usuario removido devolve 401")
    void usuarioRemovido() throws Exception {
        var token = tokenService.gerarToken(usuario);
        usuarios.delete(usuario);
        usuarios.flush();

        acessarCom("Bearer " + token, 401);
    }

    @ParameterizedTest
    @ValueSource(strings = {"UTC", "America/Sao_Paulo", "Asia/Tokyo"})
    @DisplayName("Token dura 1 hora em qualquer fuso do servidor")
    void validadeIndependeDoFuso(String fuso) {
        var original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone(fuso));
            var expiracao = JWT.decode(tokenService.gerarToken(usuario)).getExpiresAtAsInstant();
            assertThat(Duration.between(Instant.now(), expiracao))
                    .isBetween(Duration.ofMinutes(59), Duration.ofMinutes(60));
        } finally {
            TimeZone.setDefault(original);
        }
    }

    @Test
    @DisplayName("Erro inesperado devolve 500 sem detalhes internos")
    void erroInterno() throws Exception {
        var medico = """
                {"nome":"Medico","email":"duplicado@voll.med","telefone":"61999999999","crm":"123456","especialidade":"CARDIOLOGIA",
                "endereco":{"logradouro":"Rua A","bairro":"Centro","cep":"70000000","cidade":"Brasilia","uf":"DF"}}""";
        var requisicao = post("/medico").header("Authorization", "Bearer " + tokenService.gerarToken(usuario))
                .contentType(MediaType.APPLICATION_JSON).content(medico);
        mvc.perform(requisicao).andExpect(status().isCreated());

        mvc.perform(requisicao).andExpect(status().isInternalServerError())
                .andExpect(content().string("Erro interno do servidor"));
    }

    @Test
    @DisplayName("Erros do proprio Spring mantem o status correto")
    void metodoNaoSuportado() throws Exception {
        var autorizacao = "Bearer " + tokenService.gerarToken(usuario);
        mvc.perform(patch("/medico").header("Authorization", autorizacao)).andExpect(status().isMethodNotAllowed());
        mvc.perform(get("/nao-existe").header("Authorization", autorizacao)).andExpect(status().isNotFound());
    }

    private void acessarCom(String cabecalho, int esperado) throws Exception {
        mvc.perform(get("/medico").header("Authorization", cabecalho)).andExpect(status().is(esperado));
    }

    private String token(String segredo, Instant expiracao) {
        return JWT.create().withIssuer("API Voll.med").withSubject(usuario.getLogin())
                .withExpiresAt(expiracao).sign(Algorithm.HMAC256(segredo));
    }
}

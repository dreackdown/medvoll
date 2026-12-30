package dev.hugofaria.med.voll.api.domain.consulta;

import dev.hugofaria.med.voll.api.domain.ValidacaoException;
import dev.hugofaria.med.voll.api.domain.endereco.DadosEndereco;
import dev.hugofaria.med.voll.api.domain.medico.DadosCadastroMedico;
import dev.hugofaria.med.voll.api.domain.medico.Especialidade;
import dev.hugofaria.med.voll.api.domain.medico.Medico;
import dev.hugofaria.med.voll.api.domain.paciente.DadosCadastroPaciente;
import dev.hugofaria.med.voll.api.domain.paciente.Paciente;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AgendaDeConsultasTest {

    private static final String MESMO_MEDICO = "Paciente já possui uma consulta agendada com esse médico nesse dia";

    @Autowired
    private AgendaDeConsultas agenda;
    @Autowired
    private EntityManager em;

    private final LocalDate segunda = LocalDate.now().plusDays(7).with(TemporalAdjusters.next(DayOfWeek.MONDAY));
    private Medico medicoA;
    private Medico medicoB;
    private Paciente paciente;

    @BeforeEach
    void cadastrar() {
        medicoA = medico("a@voll.med", "111111");
        medicoB = medico("b@voll.med", "222222");
        paciente = paciente("p@voll.med", "000.000.000-00");
    }

    @Test
    @DisplayName("Paciente nao pode ter duas consultas com o mesmo medico no mesmo dia")
    void mesmoMedicoNoMesmoDia() {
        agendar(paciente, medicoA, 10, 0);

        assertThatThrownBy(() -> agendar(paciente, medicoA, 15, 0))
                .isInstanceOf(ValidacaoException.class).hasMessage(MESMO_MEDICO);
    }

    @Test
    @DisplayName("A regra vale para o dia inteiro, quaisquer que sejam os minutos")
    void mesmoMedicoNosExtremosDoDia() {
        agendar(paciente, medicoA, 18, 45);

        assertThatThrownBy(() -> agendar(paciente, medicoA, 7, 30))
                .isInstanceOf(ValidacaoException.class).hasMessage(MESMO_MEDICO);
    }

    @Test
    @DisplayName("Paciente pode ter consultas com medicos diferentes no mesmo dia")
    void outroMedicoNoMesmoDia() {
        agendar(paciente, medicoA, 10, 0);

        assertThat(agendar(paciente, medicoB, 15, 0).idMedico()).isEqualTo(medicoB.getId());
    }

    @Test
    @DisplayName("Paciente pode ter consulta com o mesmo medico em outro dia")
    void mesmoMedicoEmOutroDia() {
        agendar(paciente, medicoA, 10, 0);

        var terca = segunda.plusDays(1).atTime(10, 0);
        var consulta = agenda.agendar(new DadosAgendamentoConsulta(medicoA.getId(), paciente.getId(), terca, null));
        assertThat(consulta.data()).isEqualTo(terca);
    }

    @Test
    @DisplayName("Consulta cancelada nao impede um novo agendamento com o mesmo medico")
    void consultaCanceladaNaoConta() {
        var cancelada = agendar(paciente, medicoA, 10, 0);
        agenda.cancelar(new DadosCancelamentoConsulta(cancelada.id(), MotivoCancelamento.PACIENTE_DESISTIU));

        assertThat(agendar(paciente, medicoA, 10, 0).idMedico()).isEqualTo(medicoA.getId());
    }

    @Test
    @DisplayName("Consulta de outro paciente com o medico nao interfere")
    void outroPaciente() {
        agendar(paciente("q@voll.med", "111.111.111-11"), medicoA, 10, 0);

        assertThat(agendar(paciente, medicoA, 15, 0).idMedico()).isEqualTo(medicoA.getId());
    }

    @Test
    @DisplayName("Escolha automatica nao repete medico que o paciente ja tem no dia")
    void escolhaAutomatica() {
        agendar(paciente, medicoA, 10, 0);

        // Only B is left, then nobody: the result does not depend on the random order
        assertThat(agendar(paciente, null, 14, 0).idMedico()).isEqualTo(medicoB.getId());
        assertThatThrownBy(() -> agendar(paciente, null, 16, 0))
                .isInstanceOf(ValidacaoException.class).hasMessage("Não existe médico disponível nessa data!");
    }

    @Test
    @DisplayName("Paciente nao pode ter duas consultas no mesmo horario, nem com medicos diferentes")
    void mesmoHorario() {
        var mensagem = "Paciente já possui outra consulta agendada nesse mesmo horário";
        var consulta = agendar(paciente, medicoA, 10, 0);

        assertThatThrownBy(() -> agendar(paciente, medicoB, 10, 0))
                .isInstanceOf(ValidacaoException.class).hasMessage(mensagem);
        assertThatThrownBy(() -> agendar(paciente, null, 10, 0))
                .isInstanceOf(ValidacaoException.class).hasMessage(mensagem);

        agenda.cancelar(new DadosCancelamentoConsulta(consulta.id(), MotivoCancelamento.PACIENTE_DESISTIU));
        assertThat(agendar(paciente, medicoB, 10, 0).idMedico()).isEqualTo(medicoB.getId());
    }

    private DadosDetalhamentoConsulta agendar(Paciente paciente, Medico medico, int hora, int minuto) {
        return agenda.agendar(new DadosAgendamentoConsulta(medico == null ? null : medico.getId(), paciente.getId(),
                segunda.atTime(hora, minuto), Especialidade.CARDIOLOGIA));
    }

    private Medico medico(String email, String crm) {
        var medico = new Medico(new DadosCadastroMedico("Medico", email, "61999999999", crm,
                Especialidade.CARDIOLOGIA, endereco()));
        em.persist(medico);
        return medico;
    }

    private Paciente paciente(String email, String cpf) {
        var paciente = new Paciente(new DadosCadastroPaciente("Paciente", email, "61999999999", cpf, endereco()));
        em.persist(paciente);
        return paciente;
    }

    private DadosEndereco endereco() {
        return new DadosEndereco("rua xpto", "bairro", "00000000", "Brasilia", "DF", null, null);
    }
}

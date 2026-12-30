package dev.hugofaria.med.voll.api.domain.consulta.validacoes.agendamento;

import dev.hugofaria.med.voll.api.domain.consulta.DadosAgendamentoConsulta;
import dev.hugofaria.med.voll.api.domain.ValidacaoException;
import dev.hugofaria.med.voll.api.domain.consulta.ConsultaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ValidadorPacienteSemOutraConsultaComMedicoNoDia implements ValidadorAgendamentoDeConsulta {

    @Autowired
    private ConsultaRepository repository;

    public void validar(DadosAgendamentoConsulta dados) {
        // Sem medico informado, a escolha automatica ja descarta os que o paciente tem no dia
        if (dados.idMedico() == null) {
            return;
        }

        var inicioDoDia = dados.data().toLocalDate().atStartOfDay();
        var pacienteJaTemConsultaComMedico = repository.existeConsultaAtivaNoPeriodo(
                dados.idPaciente(), dados.idMedico(), inicioDoDia, inicioDoDia.plusDays(1));
        if (pacienteJaTemConsultaComMedico) {
            throw new ValidacaoException("Paciente já possui uma consulta agendada com esse médico nesse dia");
        }
    }

}

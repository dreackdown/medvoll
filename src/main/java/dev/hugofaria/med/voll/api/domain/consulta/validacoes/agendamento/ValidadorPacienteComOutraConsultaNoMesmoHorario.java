package dev.hugofaria.med.voll.api.domain.consulta.validacoes.agendamento;

import dev.hugofaria.med.voll.api.domain.ValidacaoException;
import dev.hugofaria.med.voll.api.domain.consulta.ConsultaRepository;
import dev.hugofaria.med.voll.api.domain.consulta.DadosAgendamentoConsulta;
import org.springframework.stereotype.Component;

@Component
public class ValidadorPacienteComOutraConsultaNoMesmoHorario implements ValidadorAgendamentoDeConsulta {

    private final ConsultaRepository repository;

    public ValidadorPacienteComOutraConsultaNoMesmoHorario(ConsultaRepository repository) {
        this.repository = repository;
    }

    public void validar(DadosAgendamentoConsulta dados) {
        if (repository.existsByPacienteIdAndDataAndMotivoCancelamentoIsNull(dados.idPaciente(), dados.data())) {
            throw new ValidacaoException("Paciente já possui outra consulta agendada nesse mesmo horário");
        }
    }

}

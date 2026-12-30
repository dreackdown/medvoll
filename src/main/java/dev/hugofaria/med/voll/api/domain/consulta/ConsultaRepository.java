package dev.hugofaria.med.voll.api.domain.consulta;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    @Query("""
            select count(c) > 0 from Consulta c
            where
            c.paciente.id = :idPaciente
            and
            c.medico.id = :idMedico
            and
            c.data >= :inicio
            and
            c.data < :fim
            and
            c.motivoCancelamento is null
            """)
    boolean existeConsultaAtivaNoPeriodo(Long idPaciente, Long idMedico, LocalDateTime inicio, LocalDateTime fim);

    boolean existsByMedicoIdAndDataAndMotivoCancelamentoIsNull(Long idMedico, LocalDateTime data);

    boolean existsByPacienteIdAndDataAndMotivoCancelamentoIsNull(Long idPaciente, LocalDateTime data);
}
package com.vitalvena.app.repository;

import com.vitalvena.app.model.Cita;
import com.vitalvena.app.model.Diagnostico;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

public interface DiagnosticoRepository extends Repository<Diagnostico, Long> {
    Diagnostico save(Diagnostico diagnostico);
    Optional<Diagnostico> findById(Long id);
    List<Diagnostico> findByCitaOrderByCreadoEnAsc(Cita cita);
    List<Diagnostico> findByCitaPacienteIdOrderByCreadoEnAsc(Long pacienteId);
}

package com.vitalvena.app.repository;

import com.vitalvena.app.model.Cita;
import com.vitalvena.app.model.Triaje;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface TriajeRepository extends Repository<Triaje, Long> {
    Triaje save(Triaje triaje);
    List<Triaje> findByCitaOrderByCreadoEnAsc(Cita cita);
    List<Triaje> findByCitaPacienteIdOrderByCreadoEnAsc(Long pacienteId);
    Triaje findFirstByCitaOrderByCreadoEnDesc(Cita cita);
}

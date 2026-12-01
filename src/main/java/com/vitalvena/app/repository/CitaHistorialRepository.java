package com.vitalvena.app.repository;

import com.vitalvena.app.model.Cita;
import com.vitalvena.app.model.CitaHistorial;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface CitaHistorialRepository extends Repository<CitaHistorial, Long> {
    CitaHistorial save(CitaHistorial historial);
    List<CitaHistorial> findByCitaOrderByCreadoEnAsc(Cita cita);
    List<CitaHistorial> findByCitaPacienteIdOrderByCreadoEnAsc(Long pacienteId);
}

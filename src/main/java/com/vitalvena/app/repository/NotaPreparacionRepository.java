package com.vitalvena.app.repository;

import com.vitalvena.app.model.Cita;
import com.vitalvena.app.model.NotaPreparacion;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface NotaPreparacionRepository extends Repository<NotaPreparacion, Long> {
    NotaPreparacion save(NotaPreparacion nota);
    List<NotaPreparacion> findByCitaOrderByCreadoEnAsc(Cita cita);
    List<NotaPreparacion> findByCitaPacienteIdOrderByCreadoEnAsc(Long pacienteId);
}

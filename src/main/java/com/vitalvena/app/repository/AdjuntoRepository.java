package com.vitalvena.app.repository;

import com.vitalvena.app.model.Adjunto;
import com.vitalvena.app.model.Cita;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface AdjuntoRepository extends Repository<Adjunto, Long> {
    Adjunto save(Adjunto adjunto);
    List<Adjunto> findByCitaOrderByCreadoEnAsc(Cita cita);
    List<Adjunto> findByCitaPacienteIdOrderByCreadoEnAsc(Long pacienteId);
}

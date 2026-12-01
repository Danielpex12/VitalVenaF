package com.vitalvena.app.repository;

import com.vitalvena.app.model.Adenda;
import com.vitalvena.app.model.Cita;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface AdendaRepository extends Repository<Adenda, Long> {
    Adenda save(Adenda adenda);
    List<Adenda> findByCitaOrderByCreadoEnAsc(Cita cita);
    List<Adenda> findByCitaPacienteIdOrderByCreadoEnAsc(Long pacienteId);
    List<Adenda> findByEntidadTipoAndEntidadIdOrderByCreadoEnAsc(String entidadTipo, Long entidadId);
}

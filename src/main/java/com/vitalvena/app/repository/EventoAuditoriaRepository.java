package com.vitalvena.app.repository;

import com.vitalvena.app.model.EventoAuditoria;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface EventoAuditoriaRepository extends Repository<EventoAuditoria, Long> {
    EventoAuditoria save(EventoAuditoria evento);

    @Query("select e from EventoAuditoria e where "
            + "(:usuario is null or e.usuario = :usuario) and "
            + "(:accion is null or e.accion = :accion) and "
            + "(:desde is null or e.fechaHora >= :desde) and "
            + "(:hasta is null or e.fechaHora <= :hasta) "
            + "order by e.fechaHora desc")
    List<EventoAuditoria> buscar(@Param("usuario") String usuario,
                                 @Param("accion") String accion,
                                 @Param("desde") Instant desde,
                                 @Param("hasta") Instant hasta);

    List<EventoAuditoria> findAllByOrderByFechaHoraDesc();
}

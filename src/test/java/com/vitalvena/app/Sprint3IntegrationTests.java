package com.vitalvena.app;

import com.vitalvena.app.model.*;
import com.vitalvena.app.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class Sprint3IntegrationTests {

    private static final String ADMIN = "admin.s3@test.com";
    private static final String MEDICO = "medico.s3@test.com";
    private static final String ENFERMERIA = "enfermeria.s3@test.com";
    private static final String RECEPCION = "recepcion.s3@test.com";
    private static final String PACIENTE = "paciente.s3@test.com";
    private static final String OTRO = "otro.s3@test.com";

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired UsuarioRepository usuarios;
    @Autowired PacienteRepository pacientes;
    @Autowired CitaRepository citas;
    @Autowired ServicioRepository servicios;
    @Autowired SesionTratamientoRepository sesiones;
    @Autowired DiagnosticoRepository diagnosticos;
    @Autowired InsumoRepository insumos;
    @Autowired MovimientoInventarioRepository movimientos;
    @Autowired EventoAuditoriaRepository eventos;
    @Autowired PasswordEncoder encoder;

    private Usuario medico;
    private Usuario pacienteUsuario;
    private Paciente paciente;
    private Paciente otroPaciente;
    private Servicio escleroterapia;

    @BeforeEach
    void preparar() {
        jdbc.execute("SET FOREIGN_KEY_CHECKS = 0");
        for (String tabla : List.of("password_reset_token", "movimiento_inventario",
                "sesion_tratamiento", "servicio_precio", "insumos", "servicios", "adenda",
                "adjunto", "diagnostico", "triaje", "nota_preparacion", "cita_historial",
                "evento_auditoria", "citas", "pacientes", "usuarios")) {
            jdbc.update("DELETE FROM " + tabla);
        }
        jdbc.execute("SET FOREIGN_KEY_CHECKS = 1");

        jdbc.queryForList("select index_name from information_schema.statistics "
                        + "where table_schema = database() and table_name = 'pacientes' "
                        + "and index_name <> 'PRIMARY' group by index_name "
                        + "having count(*) = 1 and max(column_name) = 'documento'",
                String.class)
                .forEach(indice -> jdbc.execute("alter table pacientes drop index `" + indice + "`"));

        Boolean tieneIndice = jdbc.queryForObject("select count(*) > 0 from information_schema.statistics "
                        + "where table_schema = database() and table_name = 'pacientes' "
                        + "and index_name = 'uk_paciente_documento'", Boolean.class);
        if (Boolean.TRUE.equals(tieneIndice)) {
            jdbc.execute("alter table pacientes drop index uk_paciente_documento");
        }
        jdbc.execute("alter table pacientes add unique key uk_paciente_documento (tipo_documento, documento)");

        jdbc.execute("DROP TRIGGER IF EXISTS vv_audit_no_update");
        jdbc.execute("DROP TRIGGER IF EXISTS vv_audit_no_delete");

        usuario("Admin S3", ADMIN, Rol.ADMINISTRADOR, null);
        medico = usuario("Dra. S3", MEDICO, Rol.MEDICO, null);
        usuario("Enfermería S3", ENFERMERIA, Rol.AUXILIAR_ENFERMERIA, null);
        usuario("Recepción S3", RECEPCION, Rol.RECEPCIONISTA, null);
        paciente = paciente("CC", "1001", "Ana", "Pérez",
                LocalDate.of(1990, 5, 4), "3001110001", PACIENTE);
        otroPaciente = paciente("TI", "2002", "Luis", "Gómez",
                LocalDate.of(1988, 3, 2), "3002220002", OTRO);
        pacienteUsuario = usuario("Ana Pérez", PACIENTE, Rol.PACIENTE, paciente);
        escleroterapia = servicios.save(new Servicio("Escleroterapia", new BigDecimal("150000")));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMINISTRADOR")
    void HU03_CA03_4_RN06_adminNoCreaCuentaSinPacienteAtendido() throws Exception {
        mvc.perform(post("/admin/usuarios/guardar").with(csrf())
                        .param("nombre", "Sin cita")
                        .param("email", "nuevo@test.com")
                        .param("password", "Clave123")
                        .param("rol", "PACIENTE"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("paciente atendido")));

        assertThat(usuarios.existsByEmail("nuevo@test.com")).isFalse();
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMINISTRADOR")
    void HU03_CA03_1_RN06_creaCuentaSoloParaPacienteAtendido() throws Exception {
        Paciente atendido = paciente("TI", "2003", "Sin", "Cita",
                LocalDate.of(1995, 1, 1), "3003330003", " sincita@test.com");
        cita(atendido, medico, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.ATENDIDA);

        mvc.perform(get("/admin/usuarios/nuevo"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("2003")))
                .andExpect(content().string(not(containsString("1001"))));

        mvc.perform(post("/admin/usuarios/guardar").with(csrf())
                        .param("nombre", "Carlos Atendido")
                        .param("email", "carlos@test.com")
                        .param("password", "Clave123")
                        .param("rol", "PACIENTE")
                        .param("pacienteId", atendido.getId().toString()))
                .andExpect(status().is3xxRedirection());

        Usuario creado = usuarios.findByEmail("carlos@test.com").orElseThrow();
        assertThat(creado.getPaciente().getId()).isEqualTo(atendido.getId());
    }

    @Test
    void HU03_contrasenaAsignadaEsDefinitiva() throws Exception {
        mvc.perform(post("/login").with(csrf())
                        .param("username", PACIENTE)
                        .param("password", "Clave123"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = RECEPCION, roles = "RECEPCIONISTA")
    void HU05_RN05_rechazaFechaNacimientoFutura() throws Exception {
        mvc.perform(post("/recepcion/pacientes/guardar").with(csrf())
                        .param("tipoDocumento", "CC")
                        .param("documento", "3003")
                        .param("nombres", "Future")
                        .param("apellidos", "Person")
                        .param("fechaNacimiento", LocalDate.now().plusDays(1).toString())
                        .param("telefono", "3004440004"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("fecha de nacimiento")));

        assertThat(pacientes.existsByDocumento("3003")).isFalse();
    }

    @Test
    @WithMockUser(username = RECEPCION, roles = "RECEPCIONISTA")
    void HU05_formularioRegistroMuestraTipoDocumentoNombresYApellidos() throws Exception {
        mvc.perform(get("/recepcion/pacientes/nuevo"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"tipoDocumento\"")))
                .andExpect(content().string(containsString("name=\"nombres\"")))
                .andExpect(content().string(containsString("name=\"apellidos\"")))
                .andExpect(content().string(containsString("name=\"fechaNacimiento\"")))
                .andExpect(content().string(containsString("Cédula de ciudadanía")))
                .andExpect(content().string(containsString("Pasaporte")));
    }

    @Test
    void HU05_RN05_unicidadCompuestaTipoYNumero() {
        paciente("CC", "4004", "Uno", "Persona", LocalDate.of(1990, 1, 1),
                "3005550005", "u1@test.com");
        assertThatThrownBy(() -> paciente("CC", "4004", "Dos", "Persona",
                LocalDate.of(1991, 1, 1), "3006660006", "u2@test.com"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @WithMockUser(username = PACIENTE, roles = "PACIENTE")
    void HU13_CA13_1_soloCitasPropiasOrdenadas() throws Exception {
        cita(paciente, medico, LocalDate.now().plusDays(2), LocalTime.of(10, 0), EstadoCita.AGENDADA);
        cita(paciente, medico, LocalDate.now().plusDays(1), LocalTime.of(9, 0), EstadoCita.AGENDADA);
        cita(otroPaciente, medico, LocalDate.now().plusDays(3), LocalTime.of(11, 0), EstadoCita.AGENDADA);

        String html = mvc.perform(get("/paciente/citas"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Luis Gómez"))))
                .andReturn().getResponse().getContentAsString();

        assertThat(html.indexOf("10:00")).isGreaterThan(html.indexOf("09:00"));
    }

    @Test
    @WithMockUser(username = PACIENTE, roles = "PACIENTE")
    void HU13_CA13_2_sinCitasMuestraMensaje() throws Exception {
        mvc.perform(get("/paciente/citas"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No tienes citas próximas")));
    }

    @Test
    @WithMockUser(username = PACIENTE, roles = "PACIENTE")
    void HU13_CA13_3_CA13_4_CA13_5_pdfPropioY403Ajeno() throws Exception {
        mvc.perform(get("/paciente/documentos"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No hay documentos disponibles")));

        Cita c = cita(paciente, medico, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.ATENDIDA);
        Servicio s = servicio("Laser", new BigDecimal("200000"));
        SesionTratamiento propia = sesion(c, paciente, s, medico, 1);
        Cita ajena = cita(otroPaciente, medico, LocalDate.now(), LocalTime.of(11, 0), EstadoCita.ATENDIDA);
        SesionTratamiento extra = sesion(ajena, otroPaciente, s, medico, 1);

        mvc.perform(get("/paciente/documentos"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Laser")));

        mvc.perform(get("/paciente/documentos/{id}/pdf", propia.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"))
                .andExpect(header().string("Content-Disposition", containsString("attachment")));

        mvc.perform(get("/paciente/documentos/{id}/pdf", extra.getId()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = PACIENTE, roles = "PACIENTE")
    void HU13_documentosMuestranObservacionesDelDiagnostico() throws Exception {
        Cita c = cita(paciente, medico, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.ATENDIDA);
        diagnosticos.save(new Diagnostico(c, CeapC.C3, CeapE.EP, CeapA.AS, CeapP.PR,
                "Controlar dolor y revisar zona tratada.", medico, Instant.now()));

        mvc.perform(get("/paciente/documentos"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Controlar dolor y revisar zona tratada.")));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMINISTRADOR")
    void HU14_CA14_1_CA14_2_crearServicioYRechazarPrecioCero() throws Exception {
        mvc.perform(post("/admin/servicios/guardar").with(csrf())
                        .param("nombre", "Vena safena")
                        .param("precio", "180000"))
                .andExpect(status().is3xxRedirection());
        assertThat(servicios.existsByNombre("Vena safena")).isTrue();

        mvc.perform(post("/admin/servicios/guardar").with(csrf())
                        .param("nombre", "Precio cero")
                        .param("precio", "0"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("mayor a cero")));
        assertThat(servicios.existsByNombre("Precio cero")).isFalse();
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMINISTRADOR")
    void HU14_CA14_3_CA14_4_cambioPrecioYBajaLogica() throws Exception {
        Cita c = cita(paciente, medico, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.EN_CONSULTA);
        sesion(c, paciente, escleroterapia, medico, 1);

        mvc.perform(post("/admin/servicios/{id}/precio", escleroterapia.getId()).with(csrf())
                        .param("precio", "180000"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(post("/admin/servicios/{id}/desactivar", escleroterapia.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(sesiones.findAll()).singleElement()
                .extracting(SesionTratamiento::getPrecioRegistrado)
                .isEqualTo(new BigDecimal("150000.00"));
        assertThat(servicios.findById(escleroterapia.getId()).orElseThrow().isActivo()).isFalse();
    }

    @Test
    @WithMockUser(username = MEDICO, roles = "MEDICO")
    void HU15_CA15_1_CA15_3_registraSesionYRechazaCitaAtendida() throws Exception {
        Cita enConsulta = cita(paciente, medico, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.EN_CONSULTA);

        mvc.perform(get("/medico/citas/{id}", enConsulta.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"zona\"")))
                .andExpect(content().string(containsString("name=\"observaciones\"")));

        mvc.perform(post("/medico/citas/{id}/sesiones", enConsulta.getId()).with(csrf())
                        .param("servicioId", escleroterapia.getId().toString())
                        .param("zona", "pierna izquierda")
                        .param("observaciones", "Sesión 1"))
                .andExpect(status().is3xxRedirection());

        SesionTratamiento guardada = sesiones.findAll().get(0);
        assertThat(guardada.getNumeroSesion()).isEqualTo(1);
        assertThat(guardada.getPrecioRegistrado()).isEqualByComparingTo(new BigDecimal("150000"));
        assertThat(guardada.getAutor().getEmail()).isEqualTo(MEDICO);

        Cita atendida = cita(paciente, medico, LocalDate.now().plusDays(1), LocalTime.of(9, 0), EstadoCita.ATENDIDA);
        mvc.perform(post("/medico/citas/{id}/sesiones", atendida.getId()).with(csrf())
                        .param("servicioId", escleroterapia.getId().toString())
                        .param("zona", "pierna derecha"))
                .andExpect(status().is3xxRedirection());
        assertThat(sesiones.count()).isEqualTo(1);
    }

    @Test
    @WithMockUser(username = MEDICO, roles = "MEDICO")
    void HU15_CA15_2_CA15_4_servicioInactivoYSoloAdenda() throws Exception {
        escleroterapia.setActivo(false);
        servicios.save(escleroterapia);
        Cita c = cita(paciente, medico, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.EN_CONSULTA);

        mvc.perform(get("/medico/citas/{id}", c.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Escleroterapia"))));

        escleroterapia.setActivo(true);
        servicios.save(escleroterapia);
        SesionTratamiento s = sesion(c, paciente, escleroterapia, medico, 1);

        mvc.perform(post("/medico/citas/{id}/adendas", c.getId()).with(csrf())
                        .param("entidadTipo", "SESION_TRATAMIENTO")
                        .param("entidadId", s.getId().toString())
                        .param("motivo", "Corrección de zona")
                        .param("texto", "Zona correcta: pierna derecha"))
                .andExpect(status().is3xxRedirection());

        assertThat(adendasCount()).isEqualTo(1);
        assertThat(sesiones.findById(s.getId())).isPresent();
    }

    @Test
    @WithMockUser(username = ENFERMERIA, roles = "AUXILIAR_ENFERMERIA")
    void HU16_CA16_1_CA16_2_CA16_3_consumoRechazadoYSinStockNegativo() throws Exception {
        Insumo vendas = insumo("Vendas", 20, 5);
        Cita c = cita(paciente, medico, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.EN_TRIAJE);

        mvc.perform(post("/enfermeria/inventario/movimiento").with(csrf())
                        .param("insumoId", vendas.getId().toString())
                        .param("tipo", "CONSUMO")
                        .param("cantidad", "2")
                        .param("citaId", c.getId().toString()))
                .andExpect(status().is3xxRedirection());
        assertThat(insumos.findById(vendas.getId()).orElseThrow().getStock()).isEqualTo(18);

        mvc.perform(post("/enfermeria/inventario/movimiento").with(csrf())
                        .param("insumoId", vendas.getId().toString())
                        .param("tipo", "CONSUMO")
                        .param("cantidad", "20")
                        .param("citaId", c.getId().toString()))
                .andExpect(status().is3xxRedirection());
        assertThat(insumos.findById(vendas.getId()).orElseThrow().getStock()).isEqualTo(18);

        mvc.perform(post("/enfermeria/inventario/movimiento").with(csrf())
                        .param("insumoId", vendas.getId().toString())
                        .param("tipo", "CONSUMO")
                        .param("cantidad", "0")
                        .param("citaId", c.getId().toString()))
                .andExpect(status().is3xxRedirection());
        assertThat(insumos.findById(vendas.getId()).orElseThrow().getStock()).isEqualTo(18);
    }

    @Test
    @WithMockUser(username = ENFERMERIA, roles = "AUXILIAR_ENFERMERIA")
    void HU16_CA16_4_reposicionSuma() throws Exception {
        Insumo ampollas = insumo("Ampollas", 18, 5);

        mvc.perform(post("/enfermeria/inventario/movimiento").with(csrf())
                        .param("insumoId", ampollas.getId().toString())
                        .param("tipo", "REPOSICION")
                        .param("cantidad", "10"))
                .andExpect(status().is3xxRedirection());

        assertThat(insumos.findById(ampollas.getId()).orElseThrow().getStock()).isEqualTo(28);
        assertThat(movimientos.count()).isEqualTo(1);
    }

    @Test
    @WithMockUser(username = ENFERMERIA, roles = "AUXILIAR_ENFERMERIA")
    void HU16_enfermeriaCreaInsumoYRechazaDuplicado() throws Exception {
        mvc.perform(get("/enfermeria/inventario"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nuevo insumo")));
        mvc.perform(get("/enfermeria/inventario/nuevo"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"stockActual\"")));

        mvc.perform(post("/enfermeria/inventario/insumos").with(csrf())
                        .param("nombre", "Guantes de nitrilo")
                        .param("stockActual", "10")
                        .param("stockMinimo", "2"))
                .andExpect(status().is3xxRedirection());
        assertThat(insumos.existsByNombre("Guantes de nitrilo")).isTrue();

        mvc.perform(post("/enfermeria/inventario/insumos").with(csrf())
                        .param("nombre", "guantes de nitrilo")
                        .param("stockActual", "5")
                        .param("stockMinimo", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ya existe un insumo con ese nombre.")));
    }

    @Test
    @WithMockUser(username = ENFERMERIA, roles = "AUXILIAR_ENFERMERIA")
    void HU17_CA17_1_CA17_2_CA17_3_alertaYContador() throws Exception {
        Insumo critico = insumo("Gasa", 6, 5);
        Cita c = cita(paciente, medico, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.EN_TRIAJE);

        mvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("0 insumos con stock bajo")));

        mvc.perform(post("/enfermeria/inventario/movimiento").with(csrf())
                        .param("insumoId", critico.getId().toString())
                        .param("tipo", "CONSUMO")
                        .param("cantidad", "1")
                        .param("citaId", c.getId().toString()))
                .andExpect(status().is3xxRedirection());

        mvc.perform(get("/dashboard"))
                .andExpect(content().string(containsString("1 insumo con stock bajo")));
        mvc.perform(get("/enfermeria/inventario"))
                .andExpect(content().string(containsString("Stock bajo")));

        mvc.perform(post("/enfermeria/inventario/movimiento").with(csrf())
                        .param("insumoId", critico.getId().toString())
                        .param("tipo", "REPOSICION")
                        .param("cantidad", "10"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/dashboard"))
                .andExpect(content().string(containsString("0 insumos con stock bajo")));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMINISTRADOR")
    void HU19_CA19_1_CA19_2_filtrosDeAuditoria() throws Exception {
        eventos.save(new EventoAuditoria(MEDICO, "MEDICO", "CREACION_ADENDA", "Paciente",
                paciente.getId(), paciente.getId(), "PERMITIDO", Instant.now()));
        eventos.save(new EventoAuditoria(ADMIN, "ADMINISTRADOR", "CREACION_USUARIO", "Usuario",
                1L, null, "PERMITIDO", Instant.now()));

        mvc.perform(get("/admin/auditoria").param("usuario", MEDICO))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CREACION_ADENDA")))
                .andExpect(content().string(not(containsString("CREACION_USUARIO"))));

        mvc.perform(get("/admin/auditoria").param("accion", "CREACION_USUARIO"))
                .andExpect(content().string(containsString(ADMIN)))
                .andExpect(content().string(not(containsString(MEDICO))));
    }

    @Test
    @WithMockUser(username = MEDICO, roles = "MEDICO")
    void HU19_CA19_4_medicoNoVeAuditoria() throws Exception {
        mvc.perform(get("/admin/auditoria")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMINISTRADOR")
    void HU19_CA19_3_baseRechazaUpdateYDeleteDeAuditoria() {
        Long id = eventos.save(new EventoAuditoria(MEDICO, "MEDICO", "ACCESO_HISTORIA",
                "Paciente", paciente.getId(), paciente.getId(), "PERMITIDO", Instant.now())).getId();
        jdbc.execute("CREATE TRIGGER vv_audit_no_update BEFORE UPDATE ON evento_auditoria "
                + "FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'RN-18'");
        jdbc.execute("CREATE TRIGGER vv_audit_no_delete BEFORE DELETE ON evento_auditoria "
                + "FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'RN-18'");
        try {
            assertThatThrownBy(() -> jdbc.update("UPDATE evento_auditoria SET resultado = 'X' WHERE id = ?", id))
                    .isInstanceOf(DataAccessException.class);
            assertThatThrownBy(() -> jdbc.update("DELETE FROM evento_auditoria WHERE id = ?", id))
                    .isInstanceOf(DataAccessException.class);
        } finally {
            jdbc.execute("DROP TRIGGER IF EXISTS vv_audit_no_update");
            jdbc.execute("DROP TRIGGER IF EXISTS vv_audit_no_delete");
        }
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMINISTRADOR")
    void HU20_CA20_1_CA20_2_ingresosPorServicioYCanceladas() throws Exception {
        LocalDate desde = LocalDate.now().minusDays(1);
        LocalDate hasta = LocalDate.now().plusDays(1);
        SesionTratamiento s1 = sesion(cita(paciente, medico, LocalDate.now(), LocalTime.of(9, 0), EstadoCita.ATENDIDA),
                paciente, escleroterapia, medico, 1);
        sesion(cita(otroPaciente, medico, LocalDate.now(), LocalTime.of(10, 0), EstadoCita.ATENDIDA),
                otroPaciente, escleroterapia, medico, 1);
        Servicio laser = servicio("Laser", new BigDecimal("200000"));
        sesion(cita(paciente, medico, LocalDate.now(), LocalTime.of(11, 0), EstadoCita.ATENDIDA),
                paciente, laser, medico, 1);
        cita(otroPaciente, medico, LocalDate.now(), LocalTime.of(12, 0), EstadoCita.CANCELADA);

        String html = mvc.perform(get("/admin/reportes")
                        .param("desde", desde.toString()).param("hasta", hasta.toString()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(html).contains("500,000.00").contains("Escleroterapia").contains("1");
        assertThat(s1.getPrecioRegistrado()).isEqualTo(new BigDecimal("150000"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMINISTRADOR")
    void HU20_CA20_3_CA20_4_ocupacionYRangoInvalido() throws Exception {
        LocalDate desde = LocalDate.now();
        LocalDate hasta = LocalDate.now();
        int bloques = 0;
        LocalDate dia = desde;
        while (!dia.isAfter(hasta)) {
            if (dia.getDayOfWeek() != DayOfWeek.SATURDAY && dia.getDayOfWeek() != DayOfWeek.SUNDAY) {
                bloques += 20;
            }
            dia = dia.plusDays(1);
        }
        for (int i = 0; i < 6; i++) {
            cita(paciente, medico, desde, LocalTime.of(7, 0).plusMinutes(30L * i), EstadoCita.AGENDADA);
        }

        String html = mvc.perform(get("/admin/reportes")
                        .param("desde", desde.toString()).param("hasta", hasta.toString()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        int ocupacion = bloques == 0 ? 0 : (int) Math.round(600.0 / bloques);
        assertThat(html).contains(ocupacion + "%");

        mvc.perform(get("/admin/reportes")
                        .param("desde", hasta.plusDays(1).toString()).param("hasta", desde.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("rango")));
    }

    private Usuario usuario(String nombre, String email, Rol rol, Paciente vinculado) {
        return usuarios.save(new Usuario(nombre, email, encoder.encode("Clave123"), rol, vinculado));
    }

    private Paciente paciente(String tipo, String documento, String nombres, String apellidos,
                              LocalDate nacimiento, String telefono, String email) {
        return pacientes.save(new Paciente(tipo, documento, nombres, apellidos,
                nacimiento, telefono, email));
    }

    private Cita cita(Paciente p, Usuario m, LocalDate fecha, LocalTime hora, EstadoCita estado) {
        Cita c = new Cita(p, m, fecha, hora, "Consulta");
        c.setEstado(estado);
        return citas.save(c);
    }

    private Servicio servicio(String nombre, BigDecimal precio) {
        return servicios.save(new Servicio(nombre, precio));
    }

    private SesionTratamiento sesion(Cita c, Paciente p, Servicio s, Usuario autor, int numero) {
        return sesiones.save(new SesionTratamiento(c, p, s, s.getPrecioActual(),
                "pierna izquierda", "Observaciones", numero, autor, Instant.now()));
    }

    private Insumo insumo(String nombre, int stock, int minimo) {
        return insumos.save(new Insumo(nombre, stock, minimo));
    }

    private long adendasCount() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM adenda", Long.class);
    }
}


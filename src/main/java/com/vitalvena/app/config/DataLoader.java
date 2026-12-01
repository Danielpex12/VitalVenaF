package com.vitalvena.app.config;

import com.vitalvena.app.model.Paciente;
import com.vitalvena.app.model.Rol;
import com.vitalvena.app.model.Usuario;
import com.vitalvena.app.repository.PacienteRepository;
import com.vitalvena.app.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner cargarUsuarios(UsuarioRepository repo, PacienteRepository pacientes,
                                     PasswordEncoder enc,
                                     @Value("${vitalvena.demo-password:}") String demoPassword) {
        return args -> {
            if (demoPassword == null || demoPassword.isBlank()) {
                return;
            }
            Paciente demoPaciente = crearPaciente(pacientes, "CC", "1000000001",
                    "María Fernanda", "López", LocalDate.of(1990, 4, 12),
                    "3001112233", "maria@demo.com");
            crear(repo, enc, "Administrador General", "admin@vitalvena.com", demoPassword, Rol.ADMINISTRADOR, null);
            crear(repo, enc, "Dra. Laura Gómez", "medico@vitalvena.com", demoPassword, Rol.MEDICO, null);
            crear(repo, enc, "Carlos Ruiz", "recepcion@vitalvena.com", demoPassword, Rol.RECEPCIONISTA, null);
            crear(repo, enc, "Ana Torres", "enfermeria@vitalvena.com", demoPassword, Rol.AUXILIAR_ENFERMERIA, null);
            crear(repo, enc, "Paciente Demo", "paciente@vitalvena.com", demoPassword, Rol.PACIENTE, demoPaciente);
        };
    }

    @Bean
    CommandLineRunner cargarPacientes(PacienteRepository repo) {
        return args -> {
            crearPaciente(repo, "CC", "1000000001", "María Fernanda", "López",
                    LocalDate.of(1990, 4, 12), "3001112233", "maria@demo.com");
            crearPaciente(repo, "CC", "1000000002", "Carlos Andrés", "Pérez",
                    LocalDate.of(1985, 8, 23), "3004445566", "carlos@demo.com");
            crearPaciente(repo, "TI", "1000000003", "Lucía", "Gómez Rojas",
                    LocalDate.of(1995, 2, 7), "3007778899", "lucia@demo.com");
        };
    }

    private void crear(UsuarioRepository repo, PasswordEncoder enc, String nombre, String email,
                       String clave, Rol rol, Paciente paciente) {
        if (!repo.existsByEmail(email)) {
            repo.save(new Usuario(nombre, email, enc.encode(clave), rol, paciente));
        }
    }

    private Paciente crearPaciente(PacienteRepository repo, String tipoDocumento, String documento,
                                   String nombres, String apellidos, LocalDate fechaNacimiento,
                                   String telefono, String email) {
        return repo.findByTipoDocumentoAndDocumento(tipoDocumento, documento)
                .orElseGet(() -> repo.save(new Paciente(tipoDocumento, documento, nombres, apellidos,
                        fechaNacimiento, telefono, email)));
    }
}

package mx.ipn.upiit.masterboys.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import mx.ipn.upiit.masterboys.model.Usuario;
import mx.ipn.upiit.masterboys.repository.UsuarioRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        String adminEmail = "admin@masterboys.com";

        if (!usuarioRepository.existsByEmail(adminEmail)) {
            Usuario admin = new Usuario();
            admin.setNombre("Administrador Master Boys");
            admin.setEmail(adminEmail);
            admin.setTelefono("0000000000");
            admin.setRol(Usuario.Rol.ADMIN);
            admin.setActivo(true);
            admin.setPasswordHash(passwordEncoder.encode("admin123"));

            usuarioRepository.save(admin);

            System.out.println("✅ ADMIN creado: " + adminEmail + " / admin123");
        }
    }
}

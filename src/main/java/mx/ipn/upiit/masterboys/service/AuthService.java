package mx.ipn.upiit.masterboys.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import mx.ipn.upiit.masterboys.dto.RegistroForm;
import mx.ipn.upiit.masterboys.model.Usuario;
import mx.ipn.upiit.masterboys.repository.UsuarioRepository;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void registrarCliente(RegistroForm form) {
        if (form.getNombre() == null || form.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("Nombre requerido");
        }
        if (form.getEmail() == null || form.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email requerido");
        }
        if (usuarioRepository.existsByEmail(form.getEmail().trim().toLowerCase())) {
            throw new IllegalArgumentException("Ese email ya está registrado");
        }
        if (form.getPassword() == null || form.getPassword().length() < 4) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 4 caracteres");
        }
        if (!form.getPassword().equals(form.getPassword2())) {
            throw new IllegalArgumentException("Las contraseñas no coinciden");
        }

        Usuario u = new Usuario();
        u.setNombre(form.getNombre().trim());
        u.setEmail(form.getEmail().trim().toLowerCase());
        u.setTelefono(form.getTelefono());
        u.setRol(Usuario.Rol.CLIENTE);
        u.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        u.setActivo(true);

        usuarioRepository.save(u);
    }
}

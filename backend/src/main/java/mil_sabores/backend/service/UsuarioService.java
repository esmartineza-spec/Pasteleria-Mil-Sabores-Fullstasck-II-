package mil_sabores.backend.service;

import mil_sabores.backend.model.Usuario;
import mil_sabores.backend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario registrar(String nombre, String email, String password) {
        String nombreNormalizado = nombre == null ? "" : nombre.trim();
        String emailNormalizado = email == null
                ? ""
                : email.trim().toLowerCase();

        if (nombreNormalizado.length() < 3) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El nombre debe tener al menos 3 caracteres."
            );
        }

        if (!emailNormalizado.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ingresa un correo válido."
            );
        }

        if (password == null || password.length() < 8) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener al menos 8 caracteres."
            );
        }

        if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una cuenta con ese correo."
            );
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(nombreNormalizado);
        usuario.setEmail(emailNormalizado);
        usuario.setPasswordHash(passwordEncoder.encode(password));
        usuario.setRol("CLIENTE");

        return usuarioRepository.save(usuario);
    }

    public String obtenerNombre(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .map(Usuario::getNombre)
                .orElse(email);
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    public Usuario actualizarRol(Long id, String rol) {
        String rolNormalizado = rol == null
                ? ""
                : rol.trim().toUpperCase(Locale.ROOT);

        if (!Set.of("CLIENTE", "VENDEDOR").contains(rolNormalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El rol debe ser CLIENTE o VENDEDOR."
            );
        }

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró el usuario."
                ));

        usuario.setRol(rolNormalizado);
        return usuarioRepository.save(usuario);
    }
    public Usuario buscarPorRefreshTokenHash(String hash) {
        return usuarioRepository.findByRefreshTokenHash(hash).orElse(null);
    }

    public Usuario guardar(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }
    public void guardarRefreshToken(String email, String hash, java.time.Instant expiry) {
        usuarioRepository.findByEmailIgnoreCase(email).ifPresent(usuario -> {
            usuario.setRefreshTokenHash(hash);
            usuario.setRefreshTokenExpiresAt(expiry);
            usuarioRepository.save(usuario);
        });
    }
}

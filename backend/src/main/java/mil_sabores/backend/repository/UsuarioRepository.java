package mil_sabores.backend.repository;

import mil_sabores.backend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
    Optional<Usuario> findByRefreshTokenHash(String refreshTokenHash);
}

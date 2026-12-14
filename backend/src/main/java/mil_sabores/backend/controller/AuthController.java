package mil_sabores.backend.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Base64;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.*;

import mil_sabores.backend.model.Usuario;
import mil_sabores.backend.service.UsuarioService;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {
    private static final String REFRESH_COOKIE = "mil_sabores_refresh";
    private static final Duration ACCESS_TTL = Duration.ofHours(1);
    private static final Duration REFRESH_TTL = Duration.ofDays(7);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final UsuarioService usuarioService;

    public AuthController(AuthenticationManager authenticationManager, JwtEncoder jwtEncoder, UsuarioService usuarioService) {
        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/registro")
    public ResponseEntity<RegistroResponse> registrar(@RequestBody RegistroRequest request) {
        Usuario usuario = usuarioService.registrar(request.nombre(), request.email(), request.password());
        return ResponseEntity.status(HttpStatus.CREATED).body(new RegistroResponse(
                usuario.getId(), usuario.getNombre(), usuario.getEmail(), usuario.getRol()));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(role -> role.replace("ROLE_", ""))
                .toList();
        Instant now = Instant.now();
        String accessToken = createAccessToken(authentication.getName(), roles, now);
        String refreshToken = newRefreshToken();
        usuarioService.guardarRefreshToken(authentication.getName(), hashToken(refreshToken), now.plus(REFRESH_TTL));
        LoginResponse body = new LoginResponse(accessToken, "Bearer", ACCESS_TTL.toSeconds(),
                authentication.getName(), usuarioService.obtenerNombre(authentication.getName()), roles);
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, refreshCookie(refreshToken, httpRequest).toString()).body(body);
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletRequest httpRequest) {
        if (refreshToken == null || refreshToken.isBlank()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        Usuario usuario = usuarioService.buscarPorRefreshTokenHash(hashToken(refreshToken));
        Instant now = Instant.now();
        if (usuario == null || usuario.getRefreshTokenExpiresAt() == null
                || !usuario.getRefreshTokenExpiresAt().isAfter(now)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .header(HttpHeaders.SET_COOKIE, expiredRefreshCookie(httpRequest).toString()).build();
        }
        List<String> roles = List.of(usuario.getRol());
        String accessToken = createAccessToken(usuario.getEmail(), roles, now);
        String rotatedRefreshToken = newRefreshToken();
        usuario.setRefreshTokenHash(hashToken(rotatedRefreshToken));
        usuario.setRefreshTokenExpiresAt(now.plus(REFRESH_TTL));
        usuarioService.guardar(usuario);
        LoginResponse body = new LoginResponse(accessToken, "Bearer", ACCESS_TTL.toSeconds(),
                usuario.getEmail(), usuario.getNombre(), roles);
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, refreshCookie(rotatedRefreshToken, httpRequest).toString()).body(body);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletRequest httpRequest) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            Usuario usuario = usuarioService.buscarPorRefreshTokenHash(hashToken(refreshToken));
            if (usuario != null) {
                usuario.setRefreshTokenHash(null);
                usuario.setRefreshTokenExpiresAt(null);
                usuarioService.guardar(usuario);
            }
        }
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, expiredRefreshCookie(httpRequest).toString()).build();
    }

    private String createAccessToken(String email, List<String> roles, Instant now) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("mil-sabores")
                .subject(email)
                .issuedAt(now)
                .expiresAt(now.plus(ACCESS_TTL))
                .claim("roles", roles)
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    private String newRefreshToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("No se pudo procesar el token de renovación.", exception);
        }
    }

    private ResponseCookie refreshCookie(String token, HttpServletRequest request) {
        return ResponseCookie.from(REFRESH_COOKIE, token).httpOnly(true).secure(request.isSecure())
                .sameSite("Lax").path("/api/v1/auth").maxAge(REFRESH_TTL).build();
    }

    private ResponseCookie expiredRefreshCookie(HttpServletRequest request) {
        return ResponseCookie.from(REFRESH_COOKIE, "").httpOnly(true).secure(request.isSecure())
                .sameSite("Lax").path("/api/v1/auth").maxAge(Duration.ZERO).build();
    }

    @GetMapping("/usuarios")
    public List<UsuarioResumenResponse> listarUsuarios() {
        return usuarioService.listarUsuarios().stream()
                .map(usuario -> new UsuarioResumenResponse(
                        usuario.getId(), usuario.getNombre(), usuario.getEmail(), usuario.getRol()))
                .toList();
    }

    @PatchMapping("/usuarios/{id}/rol")
    public ResponseEntity<UsuarioResumenResponse> actualizarRol(
            @PathVariable Long id, @RequestBody ActualizarRolRequest request) {
        Usuario usuario = usuarioService.actualizarRol(id, request.rol());
        return ResponseEntity.ok(new UsuarioResumenResponse(
                usuario.getId(), usuario.getNombre(), usuario.getEmail(), usuario.getRol()));
    }

    public record ActualizarRolRequest(String rol) {}

    public record UsuarioResumenResponse(Long id, String nombre, String email, String rol) {}

    public record LoginRequest(String email, String password) {}
    public record LoginResponse(String token, String type, long expiresInSeconds, String email, String nombre, List<String> roles) {}
    public record RegistroRequest(String nombre, String email, String password) {}
    public record RegistroResponse(Long id, String nombre, String email, String rol) {}
}

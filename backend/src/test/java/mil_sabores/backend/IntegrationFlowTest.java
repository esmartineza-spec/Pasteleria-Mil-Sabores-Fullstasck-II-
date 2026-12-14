package mil_sabores.backend;

import jakarta.servlet.http.Cookie;
import mil_sabores.backend.model.Usuario;
import mil_sabores.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:mil_sabores_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "app.jwt.secret=integration-test-secret-key-with-at-least-32-bytes"
})
class IntegrationFlowTest {
    private static final String EMAIL = "cliente.integracion@mil-sabores.test";
    private static final String PASSWORD = "PruebaSegura123!";

    @Autowired MockMvc mockMvc;
    @Autowired UsuarioRepository usuarioRepository;
    @Autowired PasswordEncoder passwordEncoder;

    @BeforeEach
    void prepararCliente() {
        usuarioRepository.deleteAll();
        Usuario cliente = new Usuario();
        cliente.setNombre("Cliente Integración");
        cliente.setEmail(EMAIL);
        cliente.setPasswordHash(passwordEncoder.encode(PASSWORD));
        cliente.setRol("CLIENTE");
        usuarioRepository.save(cliente);
    }

    @Test
    void apiProtegidaRechazaSolicitudesSinToken() throws Exception {
        mockMvc.perform(get("/api/v1/pedidos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginEmiteJwtYCatalogoAceptaElTokenDeCliente() throws Exception {
        MvcResult login = iniciarSesion();
        mockMvc.perform(get("/api/v1/productos")
                        .header("Authorization", "Bearer " + tokenDe(login)))
                .andExpect(status().isOk());
    }

    @Test
    void clienteNoPuedeCrearProductos() throws Exception {
        MvcResult login = iniciarSesion();
        mockMvc.perform(post("/api/v1/productos")
                        .header("Authorization", "Bearer " + tokenDe(login))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void refreshRotaLaCookieYLogoutLaRevoca() throws Exception {
        MvcResult login = iniciarSesion();
        Cookie refreshOriginal = login.getResponse().getCookies()[0];

        MvcResult renovacion = mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(refreshOriginal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(header().string("Set-Cookie", containsString("HttpOnly")))
                .andReturn();

        Cookie refreshRotado = renovacion.getResponse().getCookies()[0];
        mockMvc.perform(post("/api/v1/auth/refresh").cookie(refreshOriginal))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/auth/logout").cookie(refreshRotado))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/api/v1/auth/refresh").cookie(refreshRotado))
                .andExpect(status().isUnauthorized());
    }

    private MvcResult iniciarSesion() throws Exception {
        String body = "{\"email\":\"" + EMAIL + "\",\"password\":\"" + PASSWORD + "\"}";
        return mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(header().string("Set-Cookie", containsString("HttpOnly")))
                .andReturn();
    }

    private String tokenDe(MvcResult login) throws Exception {
        String response = login.getResponse().getContentAsString();
        int start = response.indexOf("\"token\":\"") + 9;
        int end = response.indexOf('\"', start);
        return response.substring(start, end);
    }
}

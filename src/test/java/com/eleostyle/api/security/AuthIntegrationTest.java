package com.eleostyle.api.security;

import com.eleostyle.api.modules.usuario.dto.CreateUsuarioRequest;
import com.eleostyle.api.modules.usuario.entity.RolUsuario;
import com.eleostyle.api.modules.usuario.entity.Usuario;
import com.eleostyle.api.modules.usuario.repository.UsuarioRepository;
import com.eleostyle.api.security.dto.AuthResponse;
import com.eleostyle.api.security.dto.LoginRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        // Asegurar que existe un usuario admin de prueba
        if (!usuarioRepository.existsByEmail("admin.test@eleostyle.com")) {
            Usuario admin = new Usuario();
            admin.setNombre("Admin Test");
            admin.setEmail("admin.test@eleostyle.com");
            admin.setPassword(passwordEncoder.encode("AdminPass123*"));
            admin.setRol(RolUsuario.ROLE_ADMIN);
            admin.setActivo(true);
            usuarioRepository.save(admin);
        }
    }

    @Test
    @DisplayName("Debe autenticar exitosamente y retornar token JWT con credenciales válidas")
    void debeIniciarSesionConExito() throws Exception {
        LoginRequest loginRequest = new LoginRequest("admin.test@eleostyle.com", "AdminPass123*");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.email").value("admin.test@eleostyle.com"))
                .andExpect(jsonPath("$.rol").value("ROLE_ADMIN"));
    }

    @Test
    @DisplayName("Debe rechazar inicio de sesión con contraseña incorrecta (401)")
    void debeRechazarPasswordErroneo() throws Exception {
        LoginRequest loginRequest = new LoginRequest("admin.test@eleostyle.com", "PasswordIncorrecto123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    @DisplayName("Debe rechazar acceso a endpoint protegido si no se envía token (401)")
    void debeRechazarSinToken() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("Debe permitir acceso a /api/auth/me y /api/usuarios con token JWT válido")
    void debeAccederConTokenValido() throws Exception {
        // 1. Obtener token mediante login
        LoginRequest loginRequest = new LoginRequest("admin.test@eleostyle.com", "AdminPass123*");
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponse authResponse = objectMapper.readValue(loginResult.getResponse().getContentAsString(), AuthResponse.class);
        String bearerToken = "Bearer " + authResponse.getToken();

        // 2. Probar /api/auth/me
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", bearerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin.test@eleostyle.com"))
                .andExpect(jsonPath("$.rol").value("ROLE_ADMIN"));

        // 3. Probar /api/usuarios (requiere ROLE_ADMIN)
        mockMvc.perform(get("/api/usuarios")
                        .header("Authorization", bearerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        // 4. Probar crear un usuario con token de ADMIN
        CreateUsuarioRequest nuevoUsuario = new CreateUsuarioRequest(
                "Costurera Principal",
                "costurera@eleostyle.com",
                "ClaveSegura123*",
                RolUsuario.ROLE_ADMIN
        );

        mockMvc.perform(post("/api/usuarios")
                        .header("Authorization", bearerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevoUsuario)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.email").value("costurera@eleostyle.com"));

        assertThat(usuarioRepository.existsByEmail("costurera@eleostyle.com")).isTrue();
    }
}

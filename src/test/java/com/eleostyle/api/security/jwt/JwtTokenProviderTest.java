package com.eleostyle.api.security.jwt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 3600000L); // 1 hora
    }

    @Test
    @DisplayName("Debe generar un token JWT y extraer claims correctamente")
    void debeGenerarYValidarToken() {
        // Act
        String token = jwtTokenProvider.generateTokenFromUser(1L, "admin@eleostyle.com", "ROLE_ADMIN");

        // Assert
        assertThat(token).isNotBlank();
        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
        assertThat(jwtTokenProvider.getUsernameFromToken(token)).isEqualTo("admin@eleostyle.com");
        assertThat(jwtTokenProvider.getUserIdFromToken(token)).isEqualTo(1L);
    }

    @Test
    @DisplayName("Debe invalidar tokens manipulados o alterados")
    void debeDetectarTokenInvalido() {
        String token = jwtTokenProvider.generateTokenFromUser(1L, "admin@eleostyle.com", "ROLE_ADMIN");
        String tokenAlterado = token + "xyz";

        assertThat(jwtTokenProvider.validateToken(tokenAlterado)).isFalse();
    }

    @Test
    @DisplayName("Debe invalidar tokens expirados")
    void debeDetectarTokenExpirado() {
        // Arrange con expiración negativa (-1000ms)
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", -1000L);
        String tokenExpirado = jwtTokenProvider.generateTokenFromUser(1L, "admin@eleostyle.com", "ROLE_ADMIN");

        // Assert
        assertThat(jwtTokenProvider.validateToken(tokenExpirado)).isFalse();
    }
}

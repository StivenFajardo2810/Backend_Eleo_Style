package com.eleostyle.api.security.controller;

import com.eleostyle.api.modules.usuario.dto.UsuarioDTO;
import com.eleostyle.api.security.dto.AuthResponse;
import com.eleostyle.api.security.dto.LoginRequest;
import com.eleostyle.api.security.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Endpoints de login y consulta de sesión")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Autentica un usuario con email y contraseña, retornando un token JWT.")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    @Operation(summary = "Obtener perfil actual", description = "Retorna los datos del usuario autenticado a partir del token JWT.",
               security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<UsuarioDTO> me(@AuthenticationPrincipal UserDetails userDetails) {
        UsuarioDTO usuario = authService.obtenerUsuarioActual(userDetails.getUsername());
        return ResponseEntity.ok(usuario);
    }
}

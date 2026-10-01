package com.eleostyle.api.security.service;

import com.eleostyle.api.modules.usuario.dto.UsuarioDTO;
import com.eleostyle.api.modules.usuario.entity.Usuario;
import com.eleostyle.api.modules.usuario.repository.UsuarioRepository;
import com.eleostyle.api.security.dto.AuthResponse;
import com.eleostyle.api.security.dto.LoginRequest;
import com.eleostyle.api.security.jwt.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UsuarioRepository usuarioRepository;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider,
                       UsuarioRepository usuarioRepository) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.usuarioRepository = usuarioRepository;
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail().toLowerCase().trim(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String token = tokenProvider.generateToken(authentication, userPrincipal.getId());

        Usuario usuario = usuarioRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        return new AuthResponse(
                token,
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getRol() != null ? usuario.getRol().name() : null
        );
    }

    public UsuarioDTO obtenerUsuarioActual(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con correo: " + email));
        return UsuarioDTO.fromEntity(usuario);
    }
}

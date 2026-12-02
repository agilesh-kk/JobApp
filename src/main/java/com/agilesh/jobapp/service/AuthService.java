package com.agilesh.jobapp.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.agilesh.jobapp.dto.AuthResponseDTO;
import com.agilesh.jobapp.dto.LoginRequestDTO;
import com.agilesh.jobapp.dto.RegisterRequestDTO;
import com.agilesh.jobapp.entity.AppUser;
import com.agilesh.jobapp.entity.Role;
import com.agilesh.jobapp.repository.UserRepository;
import com.agilesh.jobapp.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    // Create a normal USER account and log them in straight away
    public AuthResponseDTO register(RegisterRequestDTO request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken: " + request.username());
        }
        AppUser user = AppUser.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .build();
        userRepository.save(user);
        return tokenFor(request.username());
    }

    // Wrong credentials make authenticate() throw BadCredentialsException -> 401
    public AuthResponseDTO login(LoginRequestDTO request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        return tokenFor(((UserDetails) authentication.getPrincipal()).getUsername());
    }

    private AuthResponseDTO tokenFor(String username) {
        return new AuthResponseDTO(
                jwtService.generateToken(username),
                "Bearer",
                jwtService.getExpirationSeconds());
    }
}

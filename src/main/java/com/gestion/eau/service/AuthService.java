package com.gestion.eau.service;

import com.gestion.eau.dto.AuthRequest;
import com.gestion.eau.dto.AuthResponse;
import com.gestion.eau.dto.RegisterRequest;
import com.gestion.eau.entity.User;
import com.gestion.eau.exception.BusinessException;
import com.gestion.eau.repository.UserRepository;
import com.gestion.eau.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider tokenProvider) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    public AuthResponse login(AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getNom(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = tokenProvider.generateToken(request.getNom());

        return new AuthResponse(token, request.getNom());
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByNom(request.getNom())) {
            throw new BusinessException("Un utilisateur avec le nom '" + request.getNom() + "' existe déjà");
        }

        User user = new User();
        user.setNom(request.getNom());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);

        String token = tokenProvider.generateToken(user.getNom());
        return new AuthResponse(token, user.getNom());
    }
}

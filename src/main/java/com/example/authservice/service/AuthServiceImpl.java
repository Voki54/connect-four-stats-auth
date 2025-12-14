package com.example.authservice.service;

import com.example.authservice.dto.JwtResponse;
import com.example.authservice.dto.LoginRequest;
import com.example.authservice.dto.RefreshTokenRequest;
import com.example.authservice.dto.RegisterRequest;
import com.example.authservice.exception.UserAlreadyExistsException;
import com.example.authservice.exception.UserRegistrationException;
import com.example.authservice.models.RefreshToken;
import com.example.authservice.models.UserAuth;
import com.example.authservice.repository.UserAuthRepository;
import com.example.authservice.security.CustomUserDetailsService;
import com.example.authservice.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final UserAuthRepository userRepository;
    private final RefreshTokenService refreshTokenService;

    @Override
    public JwtResponse login(LoginRequest request) {

        // Аутентификация через Spring Security
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // Загружаем пользователя
        UserAuth user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException(request.getEmail()));

        return new JwtResponse(
                jwtUtil.generateAccessToken(user.getEmail()),
                refreshTokenService.create(user)
        );
    }

    @Override
    public JwtResponse register(RegisterRequest request) {
        final String userEmail = request.getEmail();

        // Проверка, что пользователь не существует
        if (userRepository.existsByEmail(userEmail)) {
            throw new UserAlreadyExistsException(
                    "User with email " + userEmail + " already exists."
            );
        }

        // Создание пользователя
        UserAuth user = new UserAuth();
        user.setEmail(userEmail);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        // user.setRole(Role.USER);

        try {
            userRepository.saveAndFlush(user);
        } catch (DataAccessException e) {
            throw new UserRegistrationException("Failed to register user", e);
        }

//        Authentication authentication = authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(
//                        request.getEmail(),
//                        request.getPassword()
//                )
//        );
//
//        SecurityContext context = SecurityContextHolder.createEmptyContext();
//        context.setAuthentication(authentication);
//        SecurityContextHolder.setContext(context);

        return new JwtResponse(
                jwtUtil.generateAccessToken(user.getEmail()),
                refreshTokenService.create(user)
        );
    }

    @Override
    @Transactional
    public JwtResponse refresh(RefreshTokenRequest request) {
        RefreshToken oldToken = refreshTokenService.verify(request.getRefreshToken());

        refreshTokenService.revoke(oldToken);

        UserAuth user = oldToken.getUserAuth();

        return new JwtResponse(
                jwtUtil.generateAccessToken(user.getEmail()),
                refreshTokenService.create(user)
        );
    }

    @Override
    public void logout(String email) {
        UserAuth user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(email));

        refreshTokenService.revokeAll(user.getAuthId());
    }
}


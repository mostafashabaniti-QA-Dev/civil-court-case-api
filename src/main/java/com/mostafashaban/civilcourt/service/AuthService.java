package com.mostafashaban.civilcourt.service;

import com.mostafashaban.civilcourt.domain.AppUser;
import com.mostafashaban.civilcourt.repository.AppUserRepository;
import com.mostafashaban.civilcourt.security.JwtService;
import com.mostafashaban.civilcourt.web.dto.LoginRequest;
import com.mostafashaban.civilcourt.web.dto.LoginResponse;
import com.mostafashaban.civilcourt.web.dto.UserResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository userRepository;
    private final JwtService jwtService;
    private final CurrentUserService currentUserService;

    public AuthService(AuthenticationManager authenticationManager,
                       AppUserRepository userRepository,
                       JwtService jwtService,
                       CurrentUserService currentUserService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        // Throws BadCredentialsException / DisabledException, mapped to 401 by the error handler.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        AppUser user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new UsernameNotFoundException("Unknown user: " + request.username()));

        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        return new LoginResponse(token, "Bearer", jwtService.getExpirationSeconds(), UserResponse.from(user));
    }

    @Transactional(readOnly = true)
    public UserResponse currentUser() {
        return UserResponse.from(currentUserService.get());
    }
}

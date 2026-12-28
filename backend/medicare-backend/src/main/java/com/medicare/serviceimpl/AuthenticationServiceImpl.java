package com.medicare.serviceimpl;

import java.time.Instant;
import java.time.Duration;
import java.util.Locale;

import com.medicare.dto.ApiDtos.AuthResponse;
import com.medicare.dto.ApiDtos.LoginRequest;
import com.medicare.dto.ApiDtos.RegisterRequest;
import com.medicare.dto.ApiDtos.UserResponse;
import com.medicare.entity.AppUser;
import com.medicare.entity.AppRole;
import com.medicare.exception.ConflictException;
import com.medicare.exception.AuthenticationFailureException;
import com.medicare.exception.ResourceNotFoundException;
import com.medicare.repository.UserRepository;
import com.medicare.service.AuthenticationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final Duration tokenTtl;

    public AuthenticationServiceImpl(UserRepository users, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder,
                                     @Value("${medicare.jwt.expiration:PT12H}") Duration tokenTtl) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.tokenTtl = tokenTtl;
    }

    @Override @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) throw new ConflictException("An account with this email already exists.");
        AppUser user = new AppUser();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(AppRole.CUSTOMER);
        return issueToken(users.save(user));
    }

    @Override @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        AppUser user = users.findByEmailIgnoreCase(request.email().trim())
                .filter(candidate -> passwordEncoder.matches(request.password(), candidate.getPasswordHash()))
                .orElseThrow(() -> new AuthenticationFailureException("Email or password is incorrect."));
        return issueToken(user);
    }

    @Override @Transactional(readOnly = true)
    public UserResponse currentUser(String email) {
        return users.findByEmailIgnoreCase(email).map(this::userResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Account was not found."));
    }

    private AuthResponse issueToken(AppUser user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("medicare-backend")
                .issuedAt(now)
                .expiresAt(now.plus(tokenTtl))
                .subject(user.getEmail())
                .claim("role", user.getRole())
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new AuthResponse(token, "Bearer", userResponse(user));
    }

    private UserResponse userResponse(AppUser user) {
        return new UserResponse(String.valueOf(user.getId()), user.getFullName(), user.getEmail(), user.getRole());
    }
}

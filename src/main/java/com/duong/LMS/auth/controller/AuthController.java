package com.duong.LMS.auth.controller;
import com.duong.LMS.auth.dto.response.AuthAccountResponse;
import com.duong.LMS.auth.service.AuthService;
import com.duong.LMS.auth.dto.response.AuthResponse;
import com.duong.LMS.auth.dto.request.LoginRequest;
import com.duong.LMS.auth.dto.request.RegisterRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @GetMapping(path = "me")
    public ResponseEntity<AuthAccountResponse> getCurrentAccount(HttpServletRequest request) {
        AuthAccountResponse currentAccount = authService.getCurrentAccount((UUID) request.getAttribute("userId"));
        return ResponseEntity.ok(currentAccount);
    }

    @PostMapping(path = "register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest registerRequest) {
        System.out.println(registerRequest);
        return ResponseEntity.ok("Success");
    }

    @PostMapping(path = "login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletResponse response) {
        UserDetails userDetails = authService.authenticate(
                loginRequest.getEmail(),
                loginRequest.getPassword()
        );

        String tokenValue = authService.generateToken(userDetails);
        AuthAccountResponse accountResponse = authService.getAuthAccount(loginRequest.getEmail());
        AuthResponse authResponse = AuthResponse.builder()
                .expiresIn(86400)
                .account(accountResponse)
                .build();

        ResponseCookie cookie = ResponseCookie.from("auth_token", tokenValue)
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(Duration.ofHours(24))
                .sameSite("Lax")
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from("auth_token", "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(Duration.ZERO)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok().build();
    }
}

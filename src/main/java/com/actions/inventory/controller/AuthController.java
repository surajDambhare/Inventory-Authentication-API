package com.actions.inventory.controller;

import com.actions.inventory.dto.LoginRequest;
import com.actions.inventory.dto.MessageResponse;
import com.actions.inventory.dto.RegisterRequest;
import com.actions.inventory.dto.TokenResponse;
import com.actions.inventory.security.CustomUserDetails;
import com.actions.inventory.service.AuthService;
import com.actions.inventory.service.CountryPolicy;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

      private static final String BEARER_PREFIX = "Bearer ";

      private final AuthService authService;
      private final CountryPolicy countryPolicy;

      public AuthController(AuthService authService, CountryPolicy countryPolicy) {
           this.authService = authService;
           this.countryPolicy = countryPolicy;
      }

    @PostMapping("/register")
    public ResponseEntity<MessageResponse> register(@Valid @RequestBody RegisterRequest request,
            @Parameter(
                    description = "ISO country code used for registration validation",
                    example = "IN",
                    required = true
            )
            @RequestHeader("X-Country-Code") String countryCode,
            HttpServletRequest httpRequest) {

        countryPolicy.validate(httpRequest);
        authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new MessageResponse("Registration successful"));
    }

      @PostMapping("/login")
      public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
          TokenResponse tokenResponse = authService.login(request);

          return ResponseEntity.ok(tokenResponse);
      }

      @PostMapping("/logout")
      public ResponseEntity<MessageResponse> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization, @AuthenticationPrincipal CustomUserDetails userDetails) {
          String token = extractBearerToken(authorization);

          authService.logout(token);

          return ResponseEntity.ok(
                  new MessageResponse(
                          userDetails.getDisplayName() + " Logged Out"));
      }

      private String extractBearerToken(String authorization) {
           if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
               throw new IllegalArgumentException("Bearer token is required");
           }
           return authorization.substring(BEARER_PREFIX.length());
      }
}
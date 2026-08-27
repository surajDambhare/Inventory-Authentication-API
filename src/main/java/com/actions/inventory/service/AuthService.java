package com.actions.inventory.service;

import com.actions.inventory.dto.AdminCreateUserRequest;
import com.actions.inventory.dto.LoginRequest;
import com.actions.inventory.dto.RegisterRequest;
import com.actions.inventory.dto.TokenResponse;
import com.actions.inventory.enums.Role;
import com.actions.inventory.model.User;
import com.actions.inventory.repository.UserRepository;
import com.actions.inventory.security.TokenBlocklist;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

     private final UserRepository userRepository;
     private final PasswordEncoder passwordEncoder;
     private final JwtService jwtService;
     private final TokenBlocklist tokenBlocklist;

     public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
             TokenBlocklist tokenBlocklist) {
             this.userRepository = userRepository;
             this.passwordEncoder = passwordEncoder;
             this.jwtService = jwtService;
             this.tokenBlocklist = tokenBlocklist;
     }

     public void register(RegisterRequest request) {
         validateUserDoesNotExist(request);

         User user = new User(request.getUsername(),
                 request.getEmail(),
                 passwordEncoder.encode(request.getPassword()),
                 Role.ROLE_USER
         );

        userRepository.save(user);
     }

     public TokenResponse login(LoginRequest request) {
         User user = userRepository.findByEmail(request.getEmail())
                 .filter(existingUser ->
                         passwordEncoder.matches(
                                 request.getPassword(),
                                 existingUser.getPasswordHash()
                         ))
                 .orElseThrow(() ->
                         new IllegalArgumentException("Invalid email or password"));

         String accessToken = jwtService.create(user);

         return new TokenResponse(
                 accessToken,
                 "Bearer",
                 jwtService.getExpirationInSeconds()
         );
     }

    public void createUserByAdmin(AdminCreateUserRequest request) {
        validateUserDoesNotExist(request.getUsername(), request.getEmail());
        User user = new User(
                request.getUsername(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                Role.ROLE_ADMIN
        );
        userRepository.save(user);
    }

     public void logout(String token) {
            Jws<Claims> parsedToken = jwtService.parse(token);

            String tokenId = parsedToken.getPayload().getId();

            tokenBlocklist.block(
                    tokenId,
                    parsedToken.getPayload().getExpiration().toInstant()
            );
     }

     private void validateUserDoesNotExist(RegisterRequest request) {
          if (userRepository.existsByUsername(request.getUsername())) {
           throw new IllegalArgumentException("Username is already in use");
          }

          if (userRepository.existsByEmail(request.getEmail())) {
           throw new IllegalArgumentException("Email is already registered");
          }
     }

    private void validateUserDoesNotExist(String username, String email) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is already in use");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }
    }

}
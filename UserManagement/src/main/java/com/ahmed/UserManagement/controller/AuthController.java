package com.ahmed.UserManagement.controller;

import java.util.Map;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import com.ahmed.UserManagement.entities.AppUser;
import com.ahmed.UserManagement.dto.AuthResponseDTO;
import com.ahmed.UserManagement.dto.LoginRequestDTO;
import com.ahmed.UserManagement.services.JwtService;
import com.ahmed.UserManagement.services.AuthService;
import com.ahmed.UserManagement.dto.RegisterRequestDTO;
import com.ahmed.UserManagement.services.RateLimitService;
import com.ahmed.UserManagement.dto.RefreshTokenRequestDTO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.ahmed.UserManagement.services.RefreshTokenService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ahmed.UserManagement.customDetails.CustomUserDetails;
import com.ahmed.UserManagement.exceptions.RateLimitExceededException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

        private final AuthService authService;
        private final RefreshTokenService refreshTokenService;
        private final JwtService jwtService;
        private final RateLimitService rateLimitService;

        public AuthController(
                        AuthService authService,
                        RefreshTokenService refreshTokenService,
                        JwtService jwtService,
                        RateLimitService rateLimitService) {

                this.authService = authService;
                this.refreshTokenService = refreshTokenService;
                this.jwtService = jwtService;
                this.rateLimitService = rateLimitService;
        }

        @PostMapping("/login")
        public ResponseEntity<AuthResponseDTO> Login(@Valid @RequestBody LoginRequestDTO dto,
                        HttpServletRequest request) {

                String ip = request.getRemoteAddr();

                if (!this.rateLimitService.allowRequest(ip + ":login")) {
                        throw new RateLimitExceededException(
                                        "Too many login attempts. Try again later.");
                }

                AuthResponseDTO response = this.authService.login(dto, ip);

                return ResponseEntity.status(HttpStatus.OK).body(response);
        }

        @PostMapping("/register")
        public ResponseEntity<String> Register(
                        @Valid @RequestBody RegisterRequestDTO dto,
                        HttpServletRequest request

        ) {
                String ip = request.getRemoteAddr();

                if (!rateLimitService.allowRequest(
                                ip + ":register")) {

                        throw new RateLimitExceededException(
                                        "Too many registration attempts. Try again later.");
                }

                String response = this.authService.register(dto);

                return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }

        @PostMapping("/refresh")
        public ResponseEntity<AuthResponseDTO> refresh(
                        @RequestBody RefreshTokenRequestDTO request) {

                AppUser user = refreshTokenService.validateAndRevoke(
                                request.getRefreshToken());

                var userDetails = CustomUserDetails.buildDetails(user);

                String newAccessToken = jwtService.generateAccessToken(userDetails);

                String newRefreshToken = refreshTokenService.createRefreshToken(user);

                List<String> roles = user.getUser_roles()
                                .stream()
                                .map(userRole -> userRole.getRoles().getName())
                                .toList();
                AuthResponseDTO response = new AuthResponseDTO(user.getUserName(),
                                newAccessToken, newRefreshToken,
                                roles);

                return ResponseEntity.status(HttpStatus.OK).body(response);
        }

        @PostMapping("/logout")
        public ResponseEntity<Map<String, String>> logout(
                        @RequestBody RefreshTokenRequestDTO request) {
                refreshTokenService.revokeToken(request.getRefreshToken());

                return ResponseEntity.ok(
                                Map.of("message", "Logged out successfully"));
        }
}
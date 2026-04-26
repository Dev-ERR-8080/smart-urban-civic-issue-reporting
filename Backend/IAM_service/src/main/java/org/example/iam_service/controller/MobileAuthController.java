package org.example.iam_service.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.example.iam_service.model.DTO.LoginRequest;
import org.example.iam_service.model.DTO.LoginResponse;
import org.example.iam_service.model.DTO.OAuthVerificationRequest;
import org.example.iam_service.model.User;
import org.example.iam_service.model.UserPrincipal;
import org.example.iam_service.service.AuthService;
import org.example.iam_service.service.OAuthUserService;
import org.example.iam_service.utils.JwtCookieUtil;
import org.example.iam_service.utils.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth/mobile")
public class MobileAuthController {

    private final OAuthUserService oAuthUserService;
    private final JwtUtil jwtUtil;
    private final AuthService authService;

    public MobileAuthController(OAuthUserService oAuthUserService, JwtUtil jwtUtil, AuthService authService) {
        this.oAuthUserService = oAuthUserService;
        this.jwtUtil = jwtUtil;
        this.authService = authService;
    }

    @PostMapping("/verify-mobile")
    public ResponseEntity<?> verifyMobileUser(@RequestBody OAuthVerificationRequest request) {
        // In a full system, you'd verify the Google/Firebase token here.
        // For testing, we extract details sent from Flutter.
        String email = request.getUserEmailId();
        String name = request.getName();
        String picture = request.getPicture();

        System.out.println("Received the API call to mobile o auth controller with data as: "+request);

        User user = oAuthUserService.findOrCreateOAuthUser(email, name, picture);
        UserPrincipal principal = new UserPrincipal(user);
        String token = jwtUtil.generateToken(principal);

        return ResponseEntity.ok(Map.of(
                "token", token,
                "role", user.getRole(),
                "userId", user.getId()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest loginDto
    ) {
        System.out.println("Login request received: " + loginDto);

        LoginResponse response = authService.login(loginDto);

        return ResponseEntity.ok(response);
    }

}
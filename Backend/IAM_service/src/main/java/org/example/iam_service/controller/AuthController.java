package org.example.iam_service.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.example.iam_service.model.DTO.AuthorityRegisterRequest;
import org.example.iam_service.model.DTO.LoginRequest;
import org.example.iam_service.model.DTO.LoginResponse;
import org.example.iam_service.model.DTO.RegisterRequest;
import org.example.iam_service.model.Role;
import org.example.iam_service.model.User;
import org.example.iam_service.service.AuthService;
import org.example.iam_service.service.OAuthUserService;
import org.example.iam_service.utils.JwtCookieUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/auth/") // for development only
public class AuthController {

    private final AuthService authService;
    private final JwtCookieUtil jwtCookieUtil;
    private final OAuthUserService oauthService;

    public AuthController(AuthService authService, JwtCookieUtil jwtCookieUtil, OAuthUserService oauthService) {
        this.authService = authService;
        this.jwtCookieUtil = jwtCookieUtil;
        this.oauthService = oauthService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @Valid @RequestBody RegisterRequest registerDto
    ) {
        authService.register(registerDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("User registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<Void> login(
            @Valid @RequestBody LoginRequest loginDto,
            HttpServletResponse response
    ) {
        System.out.println("request of login reached the auth controller with DTO: "+loginDto);
        LoginResponse requestResponse= authService.login(loginDto);
        String token = requestResponse.getToken();

        response.addHeader(
                "Set-Cookie",
                jwtCookieUtil.createJwtCookieHeader(token, false) // false = dev
        );

        return ResponseEntity.ok().build();
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid  HttpServletResponse response) {
        response.addHeader(
                "Set-Cookie",
                jwtCookieUtil.clearJwtCookieHeader(false)
        );
        return ResponseEntity.ok().build();
    }
    @GetMapping("/test")
    public ResponseEntity<String> test(){
        return ResponseEntity.ok("Auth is working properly");
    }

    @PostMapping("/oauthTest")
    public ResponseEntity<User> oauthTest(String email, String name, String picture){
        return ResponseEntity.ok(oauthService.findOrCreateOAuthUser(email,name,picture));
    }

    @PostMapping("/internal/authority/bulk-register")
    public ResponseEntity<String> bulkAuthorityRegister(
            @RequestBody List<AuthorityRegisterRequest> requests
    ) {
        return authService.AuthorityBulkRegister(requests);
    }

    @PostMapping("/internal/users/bulk-register")
    public ResponseEntity<List<String>> bulkUerRegister(
            @RequestBody List<RegisterRequest> requests
    ) {
        List<String> results = new ArrayList<>();
        for( RegisterRequest request : requests){

            String result = authService.register(request);
            results.add(result);
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(results);
    }

}

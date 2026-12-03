package com.example.auth_service.controller;

import com.example.auth_service.dto.AuthResponse;
import com.example.auth_service.dto.LoginRequest;
import com.example.auth_service.dto.RegisterRequest;
import com.example.auth_service.model.User;
import com.example.auth_service.service.AuthService;
import com.example.auth_service.service.JwtService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;


    private final JwtService jwtService;

    public AuthController(AuthService authService,JwtService jwtService){

        this.jwtService=jwtService;
        this.authService=authService;
    }

    @PostMapping("/register")
    public ResponseEntity<User> register(@Valid @RequestBody RegisterRequest request){
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request){
            User user=authService.login(request.getEmail(),request.getPassword());
            String token= jwtService.generateToken(user.getEmail(),user.getRole());
            AuthResponse response=new AuthResponse(token,user.getId(),user.getEmail(),user.getRole());
            return ResponseEntity.ok(response);
    }

}

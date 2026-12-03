package com.example.auth_service.dto;


import lombok.Data;

@Data
public class AuthResponse {

    private String token;
    private String userId;
    private String email;
    private String role;

    public AuthResponse(String token,String userId,String email,String role){
        this.token=token;
        this.userId=userId;
        this.email=email;
        this.role=role;

    }
}

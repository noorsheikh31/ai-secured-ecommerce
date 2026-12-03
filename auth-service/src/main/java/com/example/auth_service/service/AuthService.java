package com.example.auth_service.service;

import com.example.auth_service.dto.RegisterRequest;
import com.example.auth_service.model.User;
import com.example.auth_service.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,PasswordEncoder passwordEncoder){
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
    }
    public User register(RegisterRequest request){
        if(userRepository.existsByEmail(request.getEmail())){
            throw new RuntimeException("Email already registered");
        }
        String encodedPassword=passwordEncoder.encode(request.getPassword());
        User user=new User(request.getName(),request.getEmail(),encodedPassword,"CUSTOMER");
        return userRepository.save(user);
    }
    public User login(String email,String password){
        User user=userRepository.findByEmail(email).orElseThrow(()->new RuntimeException("Invalid credentials"));
        if(!passwordEncoder.matches(password,user.getPassword())){
            throw new RuntimeException("Invalid Credentials");
        }
        return user;
    }
}

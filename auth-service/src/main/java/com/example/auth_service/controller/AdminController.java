package com.example.auth_service.controller;


import com.example.auth_service.dto.UpdateRoleRequest;
import com.example.auth_service.dto.UserResponse;
import com.example.auth_service.model.User;
import com.example.auth_service.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {
    private final UserRepository userRepository;
    public AdminController(UserRepository userRepository){
        this.userRepository=userRepository;
    }


    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getAllUsers(){
        return userRepository.findAll().stream().map(user->new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        )).toList();
    }

    @GetMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getUserById(@PathVariable String id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }

    @PatchMapping("/users/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse updateUserRole(
            @PathVariable String id,
            @Valid @RequestBody UpdateRoleRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        user.setRole(request.getRole());

        User updatedUser = userRepository.save(user);

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }



//    @GetMapping("/{id}")
//    public UserResponse getUserById(@PathVariable String id){
//        return userRepository.findById(id).map(user->new UserResponse(
//                user.getId(),
//                user.getName(),
//                user.getEmail(),
//                user.getRole()
//        ));
//
//
//    }
}

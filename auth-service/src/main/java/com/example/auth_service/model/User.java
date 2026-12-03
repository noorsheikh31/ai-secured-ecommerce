package com.example.auth_service.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection="users")
public class User {

    @Id
    private String id;
    private String name;
    private String email;
    private String password;
    private String role;

    public User(String name,String email,String password,String role){

        this.name=name;
        this.email=email;
        this.password=password;
        this.role=role;
    }


}

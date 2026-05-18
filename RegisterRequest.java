package com.example.ahmad1234.Dto;

import lombok.Data;

@Data
public class RegisterRequest {


    private String username;
    private String password;

    private String email;

    private String fullName;
}
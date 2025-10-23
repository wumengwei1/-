package com.example.car_rental_system.dto;

import lombok.Data;

@Data // Lombok: 自动生成 getter 和 setter
public class LoginRequest {
    private String username;
    private String password;
}
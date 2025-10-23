package com.example.car_rental_system.dto;

import lombok.Data;

@Data
public class UserUpdateRequest {
    private String fullName;
    private String email;
    private String phoneNumber;
    private String driversLicense;
}
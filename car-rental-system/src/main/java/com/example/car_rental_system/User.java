package com.example.car_rental_system; // <-- 已修正

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true)
    private String email;

    private String phoneNumber;

    private String driversLicense;

    @Column(nullable = false)
    private String role; // 角色 (例如: 'CUSTOMER', 'ADMIN')
    @Column(nullable = false)
    private String status; // 状态 (例如: 'ACTIVE', 'DISABLED')
}
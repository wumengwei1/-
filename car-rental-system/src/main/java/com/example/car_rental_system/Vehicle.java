package com.example.car_rental_system; // <-- 已修正

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "vehicles")
public class Vehicle extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String make; // 品牌

    @Column(nullable = false)
    private String model; // 型号

    private int year; // 年份

    @Column(nullable = false, unique = true)
    private String licensePlate; // 车牌号

    @Column(nullable = false)
    private String category; // 类别 (如: '经济型', 'SUV')

    @Column(nullable = false)
    private double dailyRate; // 日租金

    @Column(nullable = false)
    private String status; // 状态 (如: 'AVAILABLE', 'RENTED', 'MAINTENANCE')

    private int currentMileage; // 当前里程
    @Column(length = 512) // 可以稍微加长 URL 字段的长度
    private String imageUrl; // 车辆图片的 URL
}
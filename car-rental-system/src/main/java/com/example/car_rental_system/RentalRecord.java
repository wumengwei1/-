package com.example.car_rental_system;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime; // 导入 Java 8 的日期时间 API

@Data
@Entity
@Table(name = "rental_records")
public class RentalRecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 我们需要知道是谁租的
    // @ManyToOne 告诉 JPA: "多个租赁记录可以对应一个用户"
    // @JoinColumn 告诉 JPA: "在 rental_records 表中创建一个 'user_id' 列来关联 users 表"
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 我们需要知道租的是哪辆车
    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(nullable = false)
    private LocalDateTime rentalTime; // 租赁开始时间

    private LocalDateTime returnTime; // 归还时间 (刚租时可以为 null)

    @Column(nullable = false)
    private String status; // 租赁状态 (例如: 'ACTIVE', 'COMPLETED')

    private Double totalCost; // 总费用 (归还时计算)
}
package com.example.car_rental_system.controller;

import com.example.car_rental_system.RentalRecord;
import com.example.car_rental_system.service.RentalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    @Autowired
    private RentalService rentalService;

    /**
     * 租车 API 接口
     * 映射到: POST http://localhost:8080/api/rentals/rent
     * 我们需要两个参数: userId 和 vehicleId
     */
    @PostMapping("/rent")
    public ResponseEntity<?> rentVehicle(@RequestParam Long userId, @RequestParam Long vehicleId) {
        try {
            RentalRecord record = rentalService.rentVehicle(userId, vehicleId);
            return ResponseEntity.ok(record); // 成功，返回 200 OK 和租赁记录
        } catch (Exception e) {
            // 如果 service 层抛出异常 (比如车不可用)，返回 400 Bad Request 和错误信息
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    /**
     * 还车 API 接口
     * 映射到: POST http://localhost:8080/api/rentals/return
     * 我们只需要 车辆ID 就能知道是谁还的车
     */
    @PostMapping("/return")
    public ResponseEntity<?> returnVehicle(@RequestParam Long vehicleId) {
        try {
            RentalRecord record = rentalService.returnVehicle(vehicleId);
            return ResponseEntity.ok(record); // 成功，返回更新后的租赁记录 (包含费用)
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage()); // 失败，返回错误信息
        }
    }
    // (确保在文件顶部导入了 java.util.List 和 org.springframework.web.bind.annotation.GetMapping)
    // (确保在文件顶部导入了 org.springframework.web.bind.annotation.PathVariable)

    /**
     * 查询用户租赁历史 API 接口
     * 映射到: GET http://localhost:8080/api/rentals/user/{userId}
     * {userId} 是一个路径变量, 比如 /api/rentals/user/1
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserHistory(@PathVariable Long userId) {
        try {
            List<RentalRecord> history = rentalService.getUserRentalHistory(userId);
            return ResponseEntity.ok(history); // 成功，返回历史记录列表
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage()); // 失败，返回错误信息
        }
    }
    /**
     * 获取总收入 API 接口
     * 映射到: GET http://localhost:8080/api/rentals/revenue
     */
    @GetMapping("/revenue")
    public ResponseEntity<?> getTotalRevenue() {
        try {
            Double revenue = rentalService.calculateTotalRevenue();
            // 返回一个 JSON 对象，例如: { "totalRevenue": 150.75 }
            return ResponseEntity.ok(Map.of("totalRevenue", revenue));
        } catch (Exception e) {
            // 一般不太可能出错，但也加上错误处理
            return ResponseEntity.internalServerError().body("无法计算总收入: " + e.getMessage());
        }
    }/**
     * (管理员) 获取每日总收入趋势数据
     * 映射到: GET http://localhost:8080/api/rentals/daily-revenue
     */
    @GetMapping("/daily-revenue")
    public ResponseEntity<?> getDailyRevenue() {
        try {
            List<Map<String, Object>> data = rentalService.getDailyRevenue();
            return ResponseEntity.ok(data);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("无法获取每日总收入数据: " + e.getMessage());
        }
    }
}
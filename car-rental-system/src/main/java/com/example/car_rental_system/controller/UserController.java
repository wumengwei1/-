package com.example.car_rental_system.controller;

import com.example.car_rental_system.User;
import com.example.car_rental_system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.car_rental_system.dto.LoginRequest;
import org.springframework.http.ResponseEntity;
import com.example.car_rental_system.dto.UserUpdateRequest;      // <-- 修复你当前错误的这一行
import com.example.car_rental_system.dto.PasswordChangeRequest;  // <-- 修复你下一个错误的这一行
import org.springframework.web.bind.annotation.PutMapping;      // <-- 你的 @PutMapping 需要这个
import org.springframework.web.bind.annotation.PathVariable;    // <-- 你的 @PathVariable 需要这个
import java.util.List;   // <-- 修复你当前错误的这一行
import java.util.Map;    // <-- 修复你下一个错误的这一行 (你的新方法 updateUserRole/Status 需要它)
import org.springframework.web.bind.annotation.GetMapping; // <-- 你的新方法 getAllUsers 需要它
import java.util.Map;

@RestController
@RequestMapping("/api/users") // 定义用户 API 的统一前缀
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户注册 API 接口
     * 映射到: POST http://localhost:8080/api/users/register
     */
    @PostMapping("/register")
    public User registerUser(@RequestBody User user) {
        return userService.registerUser(user);
    }
    /**
     * 用户登录 API 接口
     * 映射到: POST http://localhost:8080/api/users/login
     */
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) {
        try {
            User user = userService.loginUser(loginRequest.getUsername(), loginRequest.getPassword());
            return ResponseEntity.ok(user); // 登录成功, 返回 200 OK 和用户信息
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage()); // 登录失败, 返回 400 和错误信息
        }
    }
    // (确保在顶部导入了 UserUpdateRequest, PasswordChangeRequest, PathVariable, PutMapping)

    /**
     * 更新用户资料 API 接口
     * 映射到: PUT http://localhost:8080/api/users/{userId}/profile
     */
    @PutMapping("/{userId}/profile")
    public ResponseEntity<?> updateUserProfile(@PathVariable Long userId, @RequestBody UserUpdateRequest request) {
        try {
            User updatedUser = userService.updateUserProfile(userId, request);
            return ResponseEntity.ok(updatedUser); // 成功, 返回更新后的用户
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 更改密码 API 接口
     * 映射到: POST http://localhost:8080/api/users/{userId}/change-password
     */
    @PostMapping("/{userId}/change-password")
    public ResponseEntity<?> changeUserPassword(@PathVariable Long userId, @RequestBody PasswordChangeRequest request) {
        try {
            userService.changeUserPassword(userId, request);
            return ResponseEntity.ok("密码更新成功"); // 成功, 只返回一条消息
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    // (确保在文件顶部导入了 java.util.List 和 java.util.Map)
    // import java.util.List;
    // import java.util.Map;

    /**
     * (管理员) 获取所有用户 API 接口
     * 映射到: GET http://localhost:8080/api/users
     */
    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
        // **注意：** 在真实项目中，这里应该检查当前用户是否是 ADMIN
        // 并且返回的数据不应该包含密码！(可以使用 DTO 来过滤)
    }

    /**
     * (管理员) 更新用户角色 API 接口
     * 映射到: PUT http://localhost:8080/api/users/{userId}/role
     */
    @PutMapping("/{userId}/role")
    public ResponseEntity<?> updateUserRole(@PathVariable Long userId, @RequestBody Map<String, String> request) {
        try {
            String newRole = request.get("role");
            User updatedUser = userService.updateUserRole(userId, newRole);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * (管理员) 更新用户状态 API 接口
     * 映射到: PUT http://localhost:8080/api/users/{userId}/status
     */
    @PutMapping("/{userId}/status")
    public ResponseEntity<?> updateUserStatus(@PathVariable Long userId, @RequestBody Map<String, String> request) {
        try {
            String newStatus = request.get("status");
            User updatedUser = userService.updateUserStatus(userId, newStatus);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    /**
     * (管理员) 获取每日注册用户趋势数据
     * 映射到: GET http://localhost:8080/api/users/daily-registrations
     */
    @GetMapping("/daily-registrations")
    public ResponseEntity<?> getDailyUserRegistrations() {
        try {
            List<Map<String, Object>> data = userService.getDailyUserRegistrations();
            return ResponseEntity.ok(data);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("无法获取每日用户注册数据: " + e.getMessage());
        }
    }
}
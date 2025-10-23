package com.example.car_rental_system.service;

import com.example.car_rental_system.User; // 导入 User 实体
import com.example.car_rental_system.repository.UserRepository; // 导入 User 仓库
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.car_rental_system.dto.UserUpdateRequest;
import com.example.car_rental_system.dto.PasswordChangeRequest;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    /**
     * 注册一个新用户 (默认角色为 CUSTOMER)
     * @param user 从请求中传来的用户信息
     * @return 保存后的用户信息 (包含ID)
     */
    public User registerUser(User user) {
        // 在实际项目中，这里需要对密码进行加密
        // user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 设置默认角色
        user.setRole("CUSTOMER");
        user.setStatus("ACTIVE");
        return userRepository.save(user);
    }
    /**
     * 业务：用户登录
     */
    public User loginUser(String username, String password) {
        // 1. 使用我们在 UserRepository 中创建的 findByUsername 方法
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("错误：用户名 " + username + " 不存在"));

        // 2. 验证密码
        // (这是一个非常简单的明文密码比较，实际项目中必须使用加密)
        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("错误：密码不正确");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new RuntimeException("错误：该账户已被禁用");
        }
        // 3. 登录成功, 返回用户信息
        return user;
    }
    // (确保在文件顶部导入了 UserUpdateRequest 和 PasswordChangeRequest)
    // import com.example.car_rental_system.dto.UserUpdateRequest;
    // import com.example.car_rental_system.dto.PasswordChangeRequest;

    /**
     * 业务：更新用户资料
     */
    @Transactional
    public User updateUserProfile(Long userId, UserUpdateRequest request) {
        // 1. 找到用户
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("错误：用户未找到"));

        // 2. 更新资料
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setDriversLicense(request.getDriversLicense());

        // 3. 保存
        return userRepository.save(user);
    }

    /**
     * 业务：更改密码
     */
    @Transactional
    public void changeUserPassword(Long userId, PasswordChangeRequest request) {
        // 1. 找到用户
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("错误：用户未找到"));

        // 2. 验证旧密码
        if (!user.getPassword().equals(request.getOldPassword())) {
            throw new RuntimeException("错误：旧密码不正确");
        }

        // 3. (验证新密码 - 简单)
        if (request.getNewPassword() == null || request.getNewPassword().isEmpty()) {
            throw new RuntimeException("错误：新密码不能为空");
        }

        // 4. 更新密码 (实际项目这里应该加密)
        user.setPassword(request.getNewPassword());
        userRepository.save(user);
    }
    // (确保在文件顶部导入了 java.util.List)

    /**
     * 业务：(管理员) 获取所有用户列表
     */
    public List<User> getAllUsers() {
        return userRepository.findAll(); // JpaRepository 自带的方法
    }

    /**
     * 业务：(管理员) 更新用户角色
     */
    @Transactional
    public User updateUserRole(Long userId, String newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("错误：用户未找到"));

        // 简单验证一下角色名
        if (!"ADMIN".equals(newRole) && !"CUSTOMER".equals(newRole)) {
            throw new RuntimeException("错误：无效的角色名称");
        }

        user.setRole(newRole);
        return userRepository.save(user);
    }

    /**
     * 业务：(管理员) 更新用户状态 (禁用/激活)
     */
    @Transactional
    public User updateUserStatus(Long userId, String newStatus) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("错误：用户未找到"));

        // 简单验证一下状态名
        if (!"ACTIVE".equals(newStatus) && !"DISABLED".equals(newStatus)) {
            throw new RuntimeException("错误：无效的状态名称");
        }

        user.setStatus(newStatus);
        return userRepository.save(user);
    }// (未来可以添加 loginUser, findUserById 等方法)
    /**
     * 业务：获取每日注册用户趋势数据
     * 格式：[{date: "YYYY-MM-DD", count: N}, ...]
     */
    public List<Map<String, Object>> getDailyUserRegistrations() {
        List<Object[]> rawData = userRepository.countUsersByRegistrationDate();
        List<Map<String, Object>> formattedData = new java.util.ArrayList<>();
        for (Object[] row : rawData) {
            Map<String, Object> map = new java.util.HashMap<>();
            // --- 正确的转换 ---
            java.sql.Date sqlDate = (java.sql.Date) row[0]; // 先获取 sql.Date
            LocalDate localDate = sqlDate.toLocalDate();     // 再转成 LocalDate
            map.put("date", localDate.toString());           // 最后转成字符串
            // -------------------
            map.put("count", (Long) row[1]);
            formattedData.add(map);
        }
        return formattedData;
    }
}
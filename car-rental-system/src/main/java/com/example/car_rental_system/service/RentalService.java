package com.example.car_rental_system.service;

import com.example.car_rental_system.RentalRecord;
import com.example.car_rental_system.User;
import com.example.car_rental_system.Vehicle;
import com.example.car_rental_system.repository.RentalRecordRepository;
import com.example.car_rental_system.repository.UserRepository;
import com.example.car_rental_system.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // 导入事务

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class RentalService {

    @Autowired
    private RentalRecordRepository rentalRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    /**
     * 核心业务：租车
     * @Transactional 保证这个方法里的所有数据库操作要么全部成功，要么全部失败回滚。
     * (例如：我们不能在“创建了租车记录”之后，“更新车辆状态”却失败了)
     */
    @Transactional
    public RentalRecord rentVehicle(Long userId, Long vehicleId) {

        // 1. 检查用户是否存在
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("错误：未找到ID为 " + userId + " 的用户"));

        // 2. 检查车辆是否存在
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("错误：未找到ID为 " + vehicleId + " 的车辆"));

        // 3. 检查车辆是否可租
        if (!"AVAILABLE".equals(vehicle.getStatus())) {
            throw new RuntimeException("错误：车辆 " + vehicle.getLicensePlate() + " 当前不可用 (状态: " + vehicle.getStatus() + ")");
        }

        // 4. 业务逻辑：更新车辆状态
        vehicle.setStatus("RENTED"); // 将车辆状态设为“已出租”
        vehicleRepository.save(vehicle); // 保存更新后的车辆

        // 5. 业务逻辑：创建租赁记录
        RentalRecord record = new RentalRecord();
        record.setUser(user);
        record.setVehicle(vehicle);
        record.setRentalTime(LocalDateTime.now()); // 租赁时间设为当前时间
        record.setStatus("ACTIVE"); // 租赁状态设为“进行中”

        return rentalRecordRepository.save(record); // 保存并返回新的租赁记录
    }

    // (确保在文件顶部导入了 java.time.temporal.ChronoUnit 和 java.util.Optional)

    /**
     * 核心业务：还车
     */
    @Transactional
    public RentalRecord returnVehicle(Long vehicleId) {
        // 1. 检查车辆是否存在
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("错误：未找到ID为 " + vehicleId + " 的车辆"));

        // 2. 检查车辆是否真的被租出去了
        if (!"RENTED".equals(vehicle.getStatus())) {
            throw new RuntimeException("错误：车辆 " + vehicle.getLicensePlate() + " 并未被租用");
        }

        // 3. 找到这辆车 "ACTIVE" (进行中) 的租赁记录
        RentalRecord record = rentalRecordRepository.findTopByVehicleIdAndStatusOrderByRentalTimeDesc(vehicleId, "ACTIVE")
                .orElseThrow(() -> new RuntimeException("错误：未找到车辆 " + vehicleId + " 的有效租赁记录"));

        // 4. 业务逻辑：更新车辆状态
        vehicle.setStatus("AVAILABLE"); // 状态改回 "可用"
        vehicleRepository.save(vehicle);

        // 5. 业务逻辑：更新租赁记录
        record.setReturnTime(LocalDateTime.now());
        record.setStatus("COMPLETED");

        // 6. 业务逻辑：计算费用 (简化版)
        //    计算从 rentalTime 到 returnTime 经过了多少小时
        long hoursRented = ChronoUnit.HOURS.between(record.getRentalTime(), record.getReturnTime());
        //    (简化：不足1小时也算1小时)
        if (hoursRented == 0) {
            hoursRented = 1;
        }

        //    总费用 = 车辆日租金 / 24 * 租用小时数 (四舍五入到2位小数)
        double cost = (vehicle.getDailyRate() / 24.0) * hoursRented;
        record.setTotalCost(Math.round(cost * 100.0) / 100.0);

        return rentalRecordRepository.save(record); // 保存更新后的租赁记录
    }
    // (确保在文件顶部导入了 java.util.List)

    /**
     * 业务：查询某个用户的所有租赁记录
     */
    public List<RentalRecord> getUserRentalHistory(Long userId) {

        // 1. 检查用户是否存在 (可选，但良好实践)
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("错误：未找到ID为 " + userId + " 的用户");
        }

        // 2. 调用 Repository 中已有的 findByUserId 方法
        //    这个方法我们在创建 RentalRecordRepository 时就已经定义好了
        return rentalRecordRepository.findByUserId(userId);
    }
    /**
     * 业务：计算总收入
     */
    public Double calculateTotalRevenue() {
        Double total = rentalRecordRepository.getTotalRevenue();
        // 如果 rentalRecordRepository.getTotalRevenue() 返回 null (因为没有完成的记录),
        // 我们返回 0.0，而不是 null，这样前端更容易处理。
        return total != null ? total : 0.0;
    }
    /**
     * 业务：获取每日总收入趋势数据
     * 格式：[{date: "YYYY-MM-DD", revenue: N.NN}, ...]
     */
    public List<Map<String, Object>> getDailyRevenue() {
        List<Object[]> rawData = rentalRecordRepository.sumRevenueByCompletionDate();
        List<Map<String, Object>> formattedData = new java.util.ArrayList<>();
        for (Object[] row : rawData) {
            Map<String, Object> map = new java.util.HashMap<>();
            // --- 正确的转换 ---
            java.sql.Date sqlDate = (java.sql.Date) row[0];
            LocalDate localDate = sqlDate.toLocalDate();
            map.put("date", localDate.toString());
            // -------------------
            map.put("revenue", (Double) row[1]);
            formattedData.add(map);
        }
        return formattedData;
    }
}
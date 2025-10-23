package com.example.car_rental_system.service; // <-- 注意包名

import com.example.car_rental_system.Vehicle; // 导入 Vehicle 实体
import com.example.car_rental_system.repository.VehicleRepository; // 导入 Vehicle 仓库
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service // 告诉 Spring 这是一个服务 Bean
public class VehicleService {

    // 1. 依赖注入 (DI):
    //    我们请求 Spring 把之前创建的 VehicleRepository 实例"注入"到这个 service 中
    //    这样我们就可以用 vehicleRepository 来操作数据库了
    @Autowired
    private VehicleRepository vehicleRepository;

    // 2. 业务逻辑方法：获取所有车辆
    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll(); // JpaRepository 自带的方法
    }

    // 3. 业务逻辑方法：获取所有 "可用" 车辆
    public List<Vehicle> findAvailableVehicles() {
        // 这是调用我们在 VehicleRepository 中定义的 findByStatus 方法
        return vehicleRepository.findByStatus("AVAILABLE");
    }

    // 4. 业务逻辑方法：添加一辆新车
    public Vehicle addVehicle(Vehicle vehicle) {
        // 在这里可以添加业务逻辑, 比如检查车牌号是否已存在

        // 我们在保存新车前，强制设置其状态为 "AVAILABLE"
        vehicle.setStatus("AVAILABLE");

        return vehicleRepository.save(vehicle); // JpaRepository 自带的保存方法
    }

    /**
     * 业务：按类别搜索车辆
     */
    public List<Vehicle> findVehiclesByCategory(String category) {
        // 现在, 它只会返回某个类别中“可用”的车辆
        return vehicleRepository.findByCategoryAndStatus(category, "AVAILABLE");
    }
    /**
     * 业务：删除(软删除)车辆
     */
    public Vehicle deleteVehicle(Long vehicleId) {

        // 1. 检查车辆是否存在
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("错误：未找到ID为 " + vehicleId + " 的车辆"));

        // 2. 检查车辆是否被租用
        if ("RENTED".equals(vehicle.getStatus())) {
            throw new RuntimeException("错误：车辆 " + vehicle.getLicensePlate() + " 正在被租用，无法删除");
        }

        // 3. 检查车辆是否已经是"RETIRED" (报废) 状态
        if ("RETIRED".equals(vehicle.getStatus())) {
            throw new RuntimeException("错误：车辆 " + vehicle.getLicensePlate() + " 已经是报废状态");
        }

        // 4. 执行软删除：更新状态为 "RETIRED"
        vehicle.setStatus("RETIRED");

        // 5. 保存更新
        return vehicleRepository.save(vehicle);
    }
    /**
     * 业务：获取每日新增运营车辆趋势数据
     * 格式：[{date: "YYYY-MM-DD", count: N}, ...]
     */
    /**
     * 业务：获取每日新增运营车辆趋势数据
     * 格式：[{date: "YYYY-MM-DD", count: N}, ...]
     */
    public List<Map<String, Object>> getDailyNewOperationalVehicles() {
        List<Object[]> rawData = vehicleRepository.countActiveVehiclesByCreationDate();
        List<Map<String, Object>> formattedData = new java.util.ArrayList<>();
        for (Object[] row : rawData) {
            Map<String, Object> map = new java.util.HashMap<>();
            // --- 正确的转换 ---
            java.sql.Date sqlDate = (java.sql.Date) row[0];
            LocalDate localDate = sqlDate.toLocalDate();
            map.put("date", localDate.toString());
            // -------------------
            map.put("count", (Long) row[1]);
            formattedData.add(map);
        }
        return formattedData;
    }
    // (未来我们还会在这里添加 rentVehicle, returnVehicle 等方法)
}

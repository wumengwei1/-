package com.example.car_rental_system.controller; // <-- 注意包名

import com.example.car_rental_system.Vehicle; // 导入 Vehicle 实体
import com.example.car_rental_system.service.VehicleService; // 导入 Vehicle 服务
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController // 告诉 Spring 这是一个 API 控制器，它返回的是 JSON 数据
@RequestMapping("/api/vehicles") // 定义这个控制器下所有 API 的统一前缀
public class VehicleController {

    // 1. 依赖注入 (DI):
    //    请求 Spring 把 VehicleService 实例注入进来
    @Autowired
    private VehicleService vehicleService;

    // 2. 创建 API: 添加新车
    //    映射到 HTTP POST 请求: http://localhost:8080/api/vehicles
    @PostMapping
    public Vehicle addVehicle(@RequestBody Vehicle vehicle) {
        // @RequestBody 告诉 Spring 从请求的 JSON body 中解析出 Vehicle 对象
        return vehicleService.addVehicle(vehicle);
    }

    // 3. 创建 API: 获取所有可用车辆
    //    映射到 HTTP GET 请求: http://localhost:8080/api/vehicles/available
    @GetMapping("/available")
    public List<Vehicle> getAvailableVehicles() {
        return vehicleService.findAvailableVehicles();
    }

    // 4. (可选) 创建 API: 获取所有车辆
    //    映射到 HTTP GET 请求: http://localhost:8080/api/vehicles
    @GetMapping
    public List<Vehicle> getAllVehicles() {
        return vehicleService.getAllVehicles();
    }
    /**
     * 创建 API: 按类别搜索车辆
     * 映射到 HTTP GET 请求: http://localhost:8080/api/vehicles/category/经济型
     */
    @GetMapping("/category/{category}")
    public List<Vehicle> getVehiclesByCategory(@PathVariable String category) {
        return vehicleService.findVehiclesByCategory(category);
    }
    /**
     * 创建 API: 删除(软删除)车辆
     * 映射到 HTTP DELETE 请求: http://localhost:8080/api/vehicles/1
     */
    @DeleteMapping("/{vehicleId}")
    public ResponseEntity<?> deleteVehicle(@PathVariable Long vehicleId) {
        try {
            Vehicle vehicle = vehicleService.deleteVehicle(vehicleId);
            // 返回更新后的车辆信息和一条更准确的消息
            return ResponseEntity.ok().body("车辆 (ID: " + vehicleId + ") 已被成功标记为 'RETIRED'. 车辆信息: " + vehicle.toString());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage()); // 失败, 返回 400 和错误信息
        }
    }/**
     * (管理员) 获取每日新增运营车辆趋势数据
     * 映射到: GET http://localhost:8080/api/vehicles/daily-new-operational
     */
    @GetMapping("/daily-new-operational")
    public ResponseEntity<?> getDailyNewOperationalVehicles() {
        try {
            List<Map<String, Object>> data = vehicleService.getDailyNewOperationalVehicles();
            return ResponseEntity.ok(data);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("无法获取每日新增运营车辆数据: " + e.getMessage());
        }
    }
}
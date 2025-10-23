package com.example.car_rental_system.repository; // <-- 注意包名

import com.example.car_rental_system.Vehicle; // 导入 Vehicle 实体
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    // Spring Data JPA 自动生成:
    // "findBy" + "Status"
    // "SELECT * FROM vehicles WHERE status = ?"
    List<Vehicle> findByStatus(String status);

    // "findBy" + "Category"
    // "SELECT * FROM vehicles WHERE category = ?"
    // 按类别 和 状态 查找
    List<Vehicle> findByCategoryAndStatus(String category, String status);/**
     * 按日期统计每日新增车辆数 (排除已报废车辆)
     * 返回 List<Object[]>，每个Object[]包含 [创建日期 (LocalDate), 数量 (Long)]
     */
    @Query("SELECT CAST(v.createdAt AS DATE), COUNT(v) FROM Vehicle v WHERE v.status != 'RETIRED' GROUP BY CAST(v.createdAt AS DATE) ORDER BY CAST(v.createdAt AS DATE) ASC")
    List<Object[]> countActiveVehiclesByCreationDate();
}
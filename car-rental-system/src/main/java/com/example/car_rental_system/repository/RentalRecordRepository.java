package com.example.car_rental_system.repository;

import com.example.car_rental_system.RentalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional; // 确保这个 import 存在

@Repository
public interface RentalRecordRepository extends JpaRepository<RentalRecord, Long> {

    /**
     * 查找某个用户的所有租赁记录
     * (这个方法就是你报错缺少的！)
     */
    List<RentalRecord> findByUserId(Long userId);

    /**
     * 查找某辆车的所有租赁记录
     */
    List<RentalRecord> findByVehicleId(Long vehicleId);

    /**
     * 查找某辆车"进行中"的最新一条租赁记录 (用于还车)
     */
    Optional<RentalRecord> findTopByVehicleIdAndStatusOrderByRentalTimeDesc(Long vehicleId, String status);
    /**
     * 计算所有已完成租赁记录的总费用
     * @return 总收入，如果没有记录则返回 null
     */
    @Query("SELECT SUM(r.totalCost) FROM RentalRecord r WHERE r.status = 'COMPLETED'")
    Double getTotalRevenue();
    /**
     * 按日期统计每日完成租赁的总收入
     * 返回 List<Object[]>，每个Object[]包含 [完成日期 (LocalDate), 收入 (Double)]
     */
    @Query("SELECT CAST(r.returnTime AS DATE), SUM(r.totalCost) FROM RentalRecord r WHERE r.status = 'COMPLETED' GROUP BY CAST(r.returnTime AS DATE) ORDER BY CAST(r.returnTime AS DATE) ASC")
    List<Object[]> sumRevenueByCompletionDate();
}
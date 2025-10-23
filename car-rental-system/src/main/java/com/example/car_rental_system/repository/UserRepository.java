package com.example.car_rental_system.repository; // <-- 注意包名

import com.example.car_rental_system.User; // 导入 User 实体
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository // 告诉 Spring 这是一个数据仓库 Bean
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Data JPA 会自动理解这个方法名
    // "findBy" + "Username"
    // 它会自动为你生成一个 "SELECT * FROM users WHERE username = ?" 的查询
    Optional<User> findByUsername(String username);
    /**
     * 按日期统计每日注册用户数
     * 返回 List<Object[]>，每个Object[]包含 [创建日期 (LocalDate), 数量 (Long)]
     */
    @Query("SELECT CAST(u.createdAt AS DATE), COUNT(u) FROM User u GROUP BY CAST(u.createdAt AS DATE) ORDER BY CAST(u.createdAt AS DATE) ASC")
    List<Object[]> countUsersByRegistrationDate();
}
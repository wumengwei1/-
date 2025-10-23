package com.example.car_rental_system;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener; // 导入监听器

import java.time.LocalDateTime;

@MappedSuperclass // 告诉 JPA 这个类是基类，它的字段会被子类继承
@EntityListeners(AuditingEntityListener.class) // 启用 JPA 审计监听器
public abstract class BaseEntity {

    @CreatedDate // 标记为创建日期，由 JPA 自动填充
    @Column(nullable = false, updatable = false) // 不允许为空，不允许更新
    private LocalDateTime createdAt;

    @LastModifiedDate // 标记为最后修改日期，由 JPA 自动填充
    @Column(nullable = false) // 不允许为空
    private LocalDateTime updatedAt;

    // --- (可选) 添加 Getter ---
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    // -------------------------
}
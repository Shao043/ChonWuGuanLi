package com.chonwuguanli.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 预约实体类
 * 对应数据库中的appointment表，用于存储宠物的各种服务预约
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "appointment")
public class Appointment {
    
    /**
     * 预约ID，主键，自增
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    /**
     * 关联的宠物，多对一关系
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;
    
    /**
     * 服务类型，如洗澡、美容等
     */
    @Column(name = "service_type", nullable = false, length = 50)
    private String serviceType;
    
    /**
     * 预约日期时间
     */
    @Column(name = "appointment_date", nullable = false)
    private LocalDateTime appointmentDate;
    
    /**
     * 预约状态，枚举类型
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status;
    
    /**
     * 备注信息
     */
    @Column(columnDefinition = "TEXT")
    private String remarks;
    
    /**
     * 预约状态枚举
     */
    public enum Status {
        待确认, 已确认, 已完成, 已取消
    }
} 
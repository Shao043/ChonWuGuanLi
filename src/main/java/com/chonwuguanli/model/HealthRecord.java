package com.chonwuguanli.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 健康记录实体类
 * 对应数据库中的health_record表，用于存储宠物的健康检查和疫苗接种记录
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "health_record")
public class HealthRecord {
    
    /**
     * 记录ID，主键，自增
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
     * 记录类型，枚举类型，如体检、疫苗等
     */
    @Column(name = "record_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private RecordType recordType;
    
    /**
     * 记录日期
     */
    @Column(name = "record_date", nullable = false)
    private LocalDate recordDate;
    
    /**
     * 详细描述
     */
    @Column(columnDefinition = "TEXT")
    private String description;
    
    /**
     * 下次访问日期
     */
    @Column(name = "next_visit_date")
    private LocalDate nextVisitDate;
    
    /**
     * 记录类型枚举
     */
    public enum RecordType {
        体检, 疫苗
    }
} 
package com.chonwuguanli.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 宠物实体类
 * 对应数据库中的pet表，用于存储宠物的基本信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "pet")
public class Pet {
    
    /**
     * 宠物ID，主键，自增
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    /**
     * 宠物名称
     */
    @Column(nullable = false, length = 100)
    private String name;
    
    /**
     * 宠物类型，如猫、狗等
     */
    @Column(nullable = false, length = 50)
    private String type;
    
    /**
     * 宠物品种
     */
    @Column(length = 100)
    private String breed;
    
    /**
     * 宠物性别，枚举类型
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Gender gender;
    
    /**
     * 宠物出生日期
     */
    @Column(name = "birth_date")
    private LocalDate birthDate;
    
    /**
     * 宠物主人，多对一关系
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private Owner owner;
    
    /**
     * 宠物照片URL
     */
    @Column(name = "photo_url", length = 255)
    private String photoUrl;
    
    /**
     * 创建时间
     */
    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;
    
    /**
     * 宠物健康记录列表，一对多关系
     */
    @OneToMany(mappedBy = "pet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HealthRecord> healthRecords = new ArrayList<>();
    
    /**
     * 宠物预约列表，一对多关系
     */
    @OneToMany(mappedBy = "pet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Appointment> appointments = new ArrayList<>();
    
    /**
     * 宠物性别枚举
     */
    public enum Gender {
        公, 母, 未知
    }
    
    /**
     * 在实体保存到数据库前自动设置创建时间
     */
    @PrePersist
    public void prePersist() {
        if (createTime == null) {
            createTime = LocalDateTime.now();
        }
    }
} 
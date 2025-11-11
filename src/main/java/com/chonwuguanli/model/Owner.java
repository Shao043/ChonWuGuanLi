package com.chonwuguanli.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 宠物主人实体类
 * 对应数据库中的owner表，用于存储宠物主人的基本信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "owner")
public class Owner {
    
    /**
     * 主人ID，主键，自增
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    /**
     * 主人姓名
     */
    @Column(nullable = false, length = 100)
    private String name;
    
    /**
     * 联系电话
     */
    @Column(nullable = false, length = 20)
    private String phone;
    
    /**
     * 居住地址
     */
    @Column(length = 255)
    private String address;
    
    /**
     * 电子邮箱
     */
    @Column(length = 100)
    private String email;
    
    /**
     * 创建时间
     */
    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;
    
    /**
     * 主人拥有的宠物列表，一对多关系
     * 采用级联操作，删除主人时会同时删除相关的宠物
     */
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Pet> pets = new ArrayList<>();
    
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
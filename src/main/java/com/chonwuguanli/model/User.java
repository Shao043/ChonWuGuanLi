package com.chonwuguanli.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;

/**
 * 用户实体类
 * 对应数据库中的user表，用于存储系统管理员信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user")
public class User implements UserDetails {
    
    /**
     * 用户ID，主键，自增
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    /**
     * 用户名，唯一
     */
    @Column(nullable = false, unique = true, length = 50)
    private String username;
    
    /**
     * 加密后的密码
     */
    @Column(nullable = false)
    private String password;
    
    /**
     * 用户角色，如ADMIN、USER等
     */
    @Column(nullable = false, length = 20)
    private String role;
    
    /**
     * 创建时间
     */
    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;
    
    // 新增字段 - 真实姓名
    @Column(length = 50)
    private String realName;
    
    // 新增字段 - 电子邮件
    @Column(length = 100)
    private String email;
    
    // 新增字段 - 手机号码
    @Column(length = 20)
    private String phone;
    
    // 新增字段 - 头像路径
    @Column(name = "avatar_url", length = 255)
    private String avatarUrl;
    
    // 新增字段 - 简介
    @Column(length = 500)
    private String bio;
    
    /**
     * 在实体保存到数据库前自动设置创建时间
     */
    @PrePersist
    public void prePersist() {
        if (createTime == null) {
            createTime = LocalDateTime.now();
        }
    }
    
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority(this.role));
    }

    @Override
    public String getUsername() {
        return this.username;
    }
    
    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
} 
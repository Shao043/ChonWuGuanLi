-- 创建数据库
CREATE DATABASE IF NOT EXISTS pet_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE pet_management;

-- 创建用户表
CREATE TABLE IF NOT EXISTS `user` (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    role VARCHAR(20) NOT NULL COMMENT '角色',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 创建宠物主人表
CREATE TABLE IF NOT EXISTS `owner` (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主人ID',
    name VARCHAR(100) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) NOT NULL COMMENT '电话',
    address VARCHAR(255) COMMENT '地址',
    email VARCHAR(100) COMMENT '邮箱',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_phone (phone),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物主人表';

-- 创建宠物表
CREATE TABLE IF NOT EXISTS `pet` (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '宠物ID',
    name VARCHAR(100) NOT NULL COMMENT '宠物名称',
    type VARCHAR(50) NOT NULL COMMENT '宠物类型',
    breed VARCHAR(100) COMMENT '品种',
    gender ENUM('公', '母', '未知') NOT NULL DEFAULT '未知' COMMENT '性别',
    birth_date DATE COMMENT '出生日期',
    owner_id INT NOT NULL COMMENT '主人ID',
    photo_url VARCHAR(255) COMMENT '照片URL',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (owner_id) REFERENCES owner(id) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_owner_id (owner_id),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物表';

-- 创建健康记录表
CREATE TABLE IF NOT EXISTS `health_record` (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    pet_id INT NOT NULL COMMENT '宠物ID',
    record_type ENUM('体检', '疫苗') NOT NULL COMMENT '记录类型',
    record_date DATE NOT NULL COMMENT '记录日期',
    description TEXT COMMENT '描述',
    next_visit_date DATE COMMENT '下次访问日期',
    FOREIGN KEY (pet_id) REFERENCES pet(id) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_pet_id (pet_id),
    INDEX idx_record_date (record_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康记录表';

-- 创建预约表
CREATE TABLE IF NOT EXISTS `appointment` (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '预约ID',
    pet_id INT NOT NULL COMMENT '宠物ID',
    service_type VARCHAR(50) NOT NULL COMMENT '服务类型',
    appointment_date DATETIME NOT NULL COMMENT '预约日期时间',
    status ENUM('待确认', '已确认', '已完成', '已取消') NOT NULL DEFAULT '待确认' COMMENT '状态',
    remarks TEXT COMMENT '备注',
    FOREIGN KEY (pet_id) REFERENCES pet(id) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_pet_id (pet_id),
    INDEX idx_appointment_date (appointment_date),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 添加管理员用户
INSERT INTO `user` (username, password, role) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'ADMIN');
-- 注：密码为加密后的"admin123"，使用BCrypt加密

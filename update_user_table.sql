-- 为user表添加个人资料相关的列
ALTER TABLE `user` 
ADD COLUMN `real_name` VARCHAR(50) NULL COMMENT '真实姓名' AFTER `create_time`,
ADD COLUMN `email` VARCHAR(100) NULL COMMENT '电子邮箱' AFTER `real_name`,
ADD COLUMN `phone` VARCHAR(20) NULL COMMENT '手机号码' AFTER `email`,
ADD COLUMN `avatar_url` VARCHAR(255) NULL COMMENT '头像路径' AFTER `phone`,
ADD COLUMN `bio` VARCHAR(500) NULL COMMENT '个人简介' AFTER `avatar_url`; 
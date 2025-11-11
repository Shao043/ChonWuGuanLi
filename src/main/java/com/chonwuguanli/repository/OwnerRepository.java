package com.chonwuguanli.repository;

import com.chonwuguanli.model.Owner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 宠物主人数据访问接口
 * 提供对Owner实体的数据库操作
 */
@Repository
public interface OwnerRepository extends JpaRepository<Owner, Integer> {
    
    /**
     * 根据姓名模糊查询宠物主人
     * 
     * @param name 姓名关键词
     * @return 匹配的宠物主人列表
     */
    List<Owner> findByNameContaining(String name);
    
    /**
     * 根据电话号码模糊查询宠物主人
     * 
     * @param phone 电话号码关键词
     * @return 匹配的宠物主人列表
     */
    List<Owner> findByPhoneContaining(String phone);
    
    /**
     * 检查指定电话号码是否已存在
     * 
     * @param phone 电话号码
     * @return 如果电话号码已存在则返回true，否则返回false
     */
    boolean existsByPhone(String phone);
} 
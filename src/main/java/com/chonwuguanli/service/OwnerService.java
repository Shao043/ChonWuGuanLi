package com.chonwuguanli.service;

import com.chonwuguanli.dto.OwnerDTO;
import com.chonwuguanli.model.Owner;

import java.util.List;

/**
 * 宠物主人服务接口
 * 提供宠物主人相关的业务逻辑操作
 */
public interface OwnerService {
    
    /**
     * 查询所有宠物主人
     * 
     * @return 宠物主人列表
     */
    List<Owner> findAll();
    
    /**
     * 根据ID查询宠物主人
     * 
     * @param id 宠物主人ID
     * @return 匹配的宠物主人对象
     * @throws jakarta.persistence.EntityNotFoundException 如果宠物主人不存在
     */
    Owner findById(Integer id);
    
    /**
     * 创建宠物主人
     * 
     * @param ownerDTO 包含宠物主人信息的DTO对象
     * @return 创建后的宠物主人对象
     */
    Owner createOwner(OwnerDTO ownerDTO);
    
    /**
     * 更新宠物主人信息
     * 
     * @param id 宠物主人ID
     * @param ownerDTO 包含更新信息的DTO对象
     * @return 更新后的宠物主人对象
     * @throws jakarta.persistence.EntityNotFoundException 如果宠物主人不存在
     */
    Owner updateOwner(Integer id, OwnerDTO ownerDTO);
    
    /**
     * 删除宠物主人
     * 
     * @param id 宠物主人ID
     * @throws jakarta.persistence.EntityNotFoundException 如果宠物主人不存在
     */
    void deleteOwner(Integer id);
    
    /**
     * 搜索宠物主人
     * 
     * @param keyword 搜索关键词，用于匹配姓名或电话
     * @return 匹配的宠物主人列表
     */
    List<Owner> searchOwners(String keyword);
    
    /**
     * 获取宠物主人总数
     * 
     * @return 宠物主人总数
     */
    long getOwnerCount();
} 
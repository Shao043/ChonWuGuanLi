package com.chonwuguanli.service;

import com.chonwuguanli.dto.PetDTO;
import com.chonwuguanli.model.Pet;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 宠物服务接口
 * 提供宠物相关的业务逻辑操作
 */
public interface PetService {
    
    /**
     * 查询所有宠物
     * 
     * @return 宠物列表
     */
    List<Pet> findAll();
    
    /**
     * 根据ID查询宠物
     * 
     * @param id 宠物ID
     * @return 匹配的宠物对象
     * @throws jakarta.persistence.EntityNotFoundException 如果宠物不存在
     */
    Pet findById(Integer id);
    
    /**
     * 根据主人ID查询宠物列表
     * 
     * @param ownerId 主人ID
     * @return 该主人的宠物列表
     */
    List<Pet> findByOwnerId(Integer ownerId);
    
    /**
     * 创建宠物
     * 
     * @param petDTO 包含宠物信息的DTO对象
     * @return 创建后的宠物对象
     * @throws jakarta.persistence.EntityNotFoundException 如果关联的主人不存在
     */
    Pet createPet(PetDTO petDTO);
    
    /**
     * 更新宠物信息
     * 
     * @param id 宠物ID
     * @param petDTO 包含更新信息的DTO对象
     * @return 更新后的宠物对象
     * @throws jakarta.persistence.EntityNotFoundException 如果宠物不存在或关联的主人不存在
     */
    Pet updatePet(Integer id, PetDTO petDTO);
    
    /**
     * 删除宠物
     * 
     * @param id 宠物ID
     * @throws jakarta.persistence.EntityNotFoundException 如果宠物不存在
     */
    void deletePet(Integer id);
    
    /**
     * 上传宠物照片
     * 
     * @param id 宠物ID
     * @param file 上传的文件
     * @return 更新后的宠物对象，包含照片URL
     * @throws IOException 如果文件处理过程中发生IO异常
     * @throws jakarta.persistence.EntityNotFoundException 如果宠物不存在
     */
    Pet uploadPhoto(Integer id, MultipartFile file) throws IOException;
    
    /**
     * 搜索宠物
     * 
     * @param keyword 搜索关键词，用于匹配宠物名称
     * @return 匹配的宠物列表
     */
    List<Pet> searchPets(String keyword);
    
    /**
     * 获取宠物总数
     * 
     * @return 宠物总数
     */
    long getPetCount();
    
    /**
     * 获取最近添加的宠物
     * 
     * @param limit 限制结果数量
     * @return 最近添加的宠物DTO列表
     */
    List<PetDTO> getRecentPets(int limit);
} 
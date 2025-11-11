package com.chonwuguanli.repository;

import com.chonwuguanli.model.Pet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 宠物数据访问接口
 * 提供对Pet实体的数据库操作
 */
@Repository
public interface PetRepository extends JpaRepository<Pet, Integer> {
    
    /**
     * 根据主人ID查询宠物列表
     * 
     * @param ownerId 主人ID
     * @return 属于该主人的宠物列表
     */
    List<Pet> findByOwnerId(Integer ownerId);
    
    /**
     * 根据名称关键词和主人ID查询宠物
     * 
     * @param name 宠物名称关键词
     * @param ownerId 主人ID
     * @return 匹配的宠物列表
     */
    List<Pet> findByNameContainingAndOwnerId(String name, Integer ownerId);
    
    /**
     * 根据名称关键词查询宠物
     * 
     * @param name 宠物名称关键词
     * @return 匹配的宠物列表
     */
    List<Pet> findByNameContaining(String name);
    
    /**
     * 根据类型关键词查询宠物
     * 
     * @param type 宠物类型关键词
     * @return 匹配的宠物列表
     */
    List<Pet> findByTypeContaining(String type);
    
    /**
     * 根据品种关键词查询宠物
     * 
     * @param breed 宠物品种关键词
     * @return 匹配的宠物列表
     */
    List<Pet> findByBreedContaining(String breed);
    
    /**
     * 根据宠物类型和品种查询宠物
     * 
     * @param type 宠物类型
     * @param breed 宠物品种
     * @return 匹配的宠物列表
     */
    List<Pet> findByTypeAndBreed(String type, String breed);
} 
package com.chonwuguanli.dto;

import com.chonwuguanli.model.Pet;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 宠物数据传输对象
 * 用于接收和验证宠物信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PetDTO {
    
    /**
     * 宠物ID，新建时为null
     */
    private Integer id;
    
    /**
     * 宠物名称
     */
    @NotBlank(message = "宠物名称不能为空")
    private String name;
    
    /**
     * 宠物类型，如猫、狗等
     */
    @NotBlank(message = "宠物类型不能为空")
    private String type;
    
    /**
     * 宠物品种
     */
    private String breed;
    
    /**
     * 宠物性别
     */
    @NotNull(message = "性别不能为空")
    private Pet.Gender gender;
    
    /**
     * 宠物出生日期
     */
    private LocalDate birthDate;
    
    /**
     * 宠物主人ID
     */
    @NotNull(message = "主人ID不能为空")
    private Integer ownerId;
    
    /**
     * 宠物主人姓名
     * 用于展示，不参与验证
     */
    private String ownerName;
    
    /**
     * 宠物照片URL
     */
    private String photoUrl;
} 
package com.chonwuguanli.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 宠物主人数据传输对象
 * 用于接收和验证宠物主人信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OwnerDTO {
    
    /**
     * 主人ID，新建时为null
     */
    private Integer id;
    
    /**
     * 主人姓名
     */
    @NotBlank(message = "姓名不能为空")
    private String name;
    
    /**
     * 联系电话，要求为11位中国手机号
     */
    @NotBlank(message = "电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入有效的手机号码")
    private String phone;
    
    /**
     * 居住地址
     */
    private String address;
    
    /**
     * 电子邮箱
     */
    @Email(message = "请输入有效的邮箱")
    private String email;
} 
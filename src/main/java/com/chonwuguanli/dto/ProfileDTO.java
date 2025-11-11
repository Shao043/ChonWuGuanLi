package com.chonwuguanli.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfileDTO {
    
    @Size(max = 50, message = "姓名最多50个字符")
    private String realName;
    
    @Email(message = "请输入有效的邮箱地址")
    private String email;
    
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入有效的手机号码", groups = {ExtraValidation.class})
    private String phone;
    
    @Size(max = 500, message = "简介最多500个字符")
    private String bio;
    
    // 用于分组校验
    public interface ExtraValidation {}
} 
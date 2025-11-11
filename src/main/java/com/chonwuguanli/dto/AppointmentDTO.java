package com.chonwuguanli.dto;

import com.chonwuguanli.model.Appointment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 预约数据传输对象
 * 用于接收和验证预约信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentDTO {
    
    /**
     * 预约ID，新建时为null
     */
    private Integer id;
    
    /**
     * 关联的宠物ID
     */
    @NotNull(message = "宠物ID不能为空")
    private Integer petId;
    
    /**
     * 宠物名称
     * 用于展示，不参与验证
     */
    private String petName;
    
    /**
     * 服务类型，如洗澡、美容等
     */
    @NotBlank(message = "服务类型不能为空")
    private String serviceType;
    
    /**
     * 预约日期时间
     */
    @NotNull(message = "预约日期时间不能为空")
    private LocalDateTime appointmentDate;
    
    /**
     * 预约状态
     */
    private Appointment.Status status;
    
    /**
     * 备注信息
     */
    private String remarks;
    
    /**
     * 状态文本
     * 用于前端展示
     */
    private String statusText;
    
    /**
     * 状态类型
     * 用于前端设置样式，例如"success"、"warning"等
     */
    private String statusType;
} 
package com.chonwuguanli.dto;

import com.chonwuguanli.model.HealthRecord;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 健康记录数据传输对象
 * 用于接收和验证健康记录信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HealthRecordDTO {
    
    /**
     * 记录ID，新建时为null
     */
    private Integer id;
    
    /**
     * 关联的宠物ID
     */
    @NotNull(message = "宠物ID不能为空")
    private Integer petId;
    
    /**
     * 记录类型：体检或疫苗
     */
    @NotNull(message = "记录类型不能为空")
    private HealthRecord.RecordType recordType;
    
    /**
     * 记录日期
     */
    @NotNull(message = "记录日期不能为空")
    private LocalDate recordDate;
    
    /**
     * 详细描述
     */
    private String description;
    
    /**
     * 下次访问日期
     */
    private LocalDate nextVisitDate;
} 
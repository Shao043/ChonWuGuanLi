package com.chonwuguanli.service;

import com.chonwuguanli.dto.HealthRecordDTO;
import com.chonwuguanli.model.HealthRecord;

import java.time.LocalDate;
import java.util.List;

/**
 * 健康记录服务接口
 * 提供健康记录相关的业务逻辑操作
 */
public interface HealthRecordService {
    
    /**
     * 查询所有健康记录
     * 
     * @return 健康记录列表
     */
    List<HealthRecord> findAll();
    
    /**
     * 根据ID查询健康记录
     * 
     * @param id 健康记录ID
     * @return 匹配的健康记录对象
     * @throws jakarta.persistence.EntityNotFoundException 如果健康记录不存在
     */
    HealthRecord findById(Integer id);
    
    /**
     * 根据宠物ID查询健康记录
     * 
     * @param petId 宠物ID
     * @return 该宠物的健康记录列表
     */
    List<HealthRecord> findByPetId(Integer petId);
    
    /**
     * 创建健康记录
     * 
     * @param healthRecordDTO 包含健康记录信息的DTO对象
     * @return 创建后的健康记录对象
     * @throws jakarta.persistence.EntityNotFoundException 如果关联的宠物不存在
     */
    HealthRecord createHealthRecord(HealthRecordDTO healthRecordDTO);
    
    /**
     * 更新健康记录
     * 
     * @param id 健康记录ID
     * @param healthRecordDTO 包含更新信息的DTO对象
     * @return 更新后的健康记录对象
     * @throws jakarta.persistence.EntityNotFoundException 如果健康记录或关联的宠物不存在
     */
    HealthRecord updateHealthRecord(Integer id, HealthRecordDTO healthRecordDTO);
    
    /**
     * 删除健康记录
     * 
     * @param id 健康记录ID
     * @throws jakarta.persistence.EntityNotFoundException 如果健康记录不存在
     */
    void deleteHealthRecord(Integer id);
    
    /**
     * 根据记录类型查询健康记录
     * 
     * @param petId 宠物ID
     * @param recordType 记录类型
     * @return 匹配的健康记录列表
     */
    List<HealthRecord> findByPetIdAndRecordType(Integer petId, HealthRecord.RecordType recordType);
    
    /**
     * 根据日期范围查询健康记录
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 该日期范围内的健康记录列表
     */
    List<HealthRecord> findByDateRange(LocalDate startDate, LocalDate endDate);
    
    /**
     * 获取健康记录总数
     * 
     * @return 健康记录总数
     */
    long getHealthRecordCount();
} 
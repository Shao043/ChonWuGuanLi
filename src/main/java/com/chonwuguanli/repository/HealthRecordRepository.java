package com.chonwuguanli.repository;

import com.chonwuguanli.model.HealthRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 健康记录数据访问接口
 * 提供对HealthRecord实体的数据库操作
 */
@Repository
public interface HealthRecordRepository extends JpaRepository<HealthRecord, Integer> {
    
    /**
     * 根据宠物ID查询健康记录
     * 
     * @param petId 宠物ID
     * @return 该宠物的所有健康记录
     */
    List<HealthRecord> findByPetId(Integer petId);
    
    /**
     * 根据宠物ID和记录类型查询健康记录
     * 
     * @param petId 宠物ID
     * @param recordType 记录类型(体检/疫苗)
     * @return 匹配的健康记录列表
     */
    List<HealthRecord> findByPetIdAndRecordType(Integer petId, HealthRecord.RecordType recordType);
    
    /**
     * 查询指定日期范围内的健康记录
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 该日期范围内的健康记录列表
     */
    List<HealthRecord> findByRecordDateBetween(LocalDate startDate, LocalDate endDate);
    
    /**
     * 根据宠物ID和日期范围查询健康记录
     * 
     * @param petId 宠物ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 匹配的健康记录列表
     */
    List<HealthRecord> findByPetIdAndRecordDateBetween(Integer petId, LocalDate startDate, LocalDate endDate);
} 
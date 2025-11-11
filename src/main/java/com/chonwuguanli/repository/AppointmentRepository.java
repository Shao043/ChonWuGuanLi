package com.chonwuguanli.repository;

import com.chonwuguanli.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约数据访问接口
 * 提供对Appointment实体的数据库操作
 */
@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {
    
    /**
     * 根据宠物ID查询预约
     * 
     * @param petId 宠物ID
     * @return 该宠物的所有预约
     */
    List<Appointment> findByPetId(Integer petId);
    
    /**
     * 根据预约状态查询预约
     * 
     * @param status 预约状态
     * @return 特定状态的预约列表
     */
    List<Appointment> findByStatus(Appointment.Status status);
    
    /**
     * 查询指定日期时间范围内的预约
     * 
     * @param startDate 开始日期时间
     * @param endDate 结束日期时间
     * @return 该时间范围内的预约列表
     */
    List<Appointment> findByAppointmentDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 统计指定日期时间范围内的预约数量
     * 
     * @param startDate 开始日期时间
     * @param endDate 结束日期时间
     * @return 该时间范围内的预约数量
     */
    long countByAppointmentDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 根据宠物ID和预约状态查询预约
     * 
     * @param petId 宠物ID
     * @param status 预约状态
     * @return 匹配的预约列表
     */
    List<Appointment> findByPetIdAndStatus(Integer petId, Appointment.Status status);
    
    /**
     * 根据宠物ID和日期时间范围查询预约
     * 
     * @param petId 宠物ID
     * @param startDate 开始日期时间
     * @param endDate 结束日期时间
     * @return 匹配的预约列表
     */
    List<Appointment> findByPetIdAndAppointmentDateBetween(Integer petId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 根据服务类型包含关键词查询预约
     * 
     * @param keyword 关键词
     * @return 匹配的预约列表
     */
    List<Appointment> findByServiceTypeContaining(String keyword);
    
    /**
     * 根据备注包含关键词查询预约
     * 
     * @param keyword 关键词
     * @return 匹配的预约列表
     */
    List<Appointment> findByRemarksContaining(String keyword);
    
    /**
     * 根据宠物名称包含关键词查询预约
     * 
     * @param keyword 关键词
     * @return 匹配的预约列表
     */
    @Query("SELECT a FROM Appointment a JOIN a.pet p WHERE p.name LIKE %:keyword%")
    List<Appointment> findByPetNameContaining(@Param("keyword") String keyword);
} 
package com.chonwuguanli.service;

import com.chonwuguanli.dto.AppointmentDTO;
import com.chonwuguanli.model.Appointment;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约服务接口
 * 提供预约相关的业务逻辑操作
 */
public interface AppointmentService {
    
    /**
     * 查询所有预约
     * 
     * @return 预约列表
     */
    List<Appointment> findAll();
    
    /**
     * 根据ID查询预约
     * 
     * @param id 预约ID
     * @return 匹配的预约对象
     * @throws jakarta.persistence.EntityNotFoundException 如果预约不存在
     */
    Appointment findById(Integer id);
    
    /**
     * 根据宠物ID查询预约
     * 
     * @param petId 宠物ID
     * @return 该宠物的预约列表
     */
    List<Appointment> findByPetId(Integer petId);
    
    /**
     * 创建预约
     * 
     * @param appointmentDTO 包含预约信息的DTO对象
     * @return 创建后的预约对象
     * @throws jakarta.persistence.EntityNotFoundException 如果关联的宠物不存在
     */
    Appointment createAppointment(AppointmentDTO appointmentDTO);
    
    /**
     * 更新预约
     * 
     * @param id 预约ID
     * @param appointmentDTO 包含更新信息的DTO对象
     * @return 更新后的预约对象
     * @throws jakarta.persistence.EntityNotFoundException 如果预约或关联的宠物不存在
     */
    Appointment updateAppointment(Integer id, AppointmentDTO appointmentDTO);
    
    /**
     * 更新预约状态
     * 
     * @param id 预约ID
     * @param status 新的状态
     * @return 更新后的预约对象
     * @throws jakarta.persistence.EntityNotFoundException 如果预约不存在
     */
    Appointment updateAppointmentStatus(Integer id, Appointment.Status status);
    
    /**
     * 删除预约
     * 
     * @param id 预约ID
     * @throws jakarta.persistence.EntityNotFoundException 如果预约不存在
     */
    void deleteAppointment(Integer id);
    
    /**
     * 根据状态查询预约
     * 
     * @param status 预约状态
     * @return 匹配的预约列表
     */
    List<Appointment> findByStatus(Appointment.Status status);
    
    /**
     * 根据日期时间范围查询预约
     * 
     * @param startDate 开始日期时间
     * @param endDate 结束日期时间
     * @return 该日期时间范围内的预约列表
     */
    List<Appointment> findByDateTimeRange(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 根据日期查询预约列表
     * 
     * @param date 预约日期
     * @return 该日期的预约列表
     */
    List<Appointment> findByAppointmentDate(LocalDate date);
    
    /**
     * 根据开始和结束时间查询预约
     * 
     * @param start 开始时间
     * @param end 结束时间
     * @return 时间范围内的预约列表
     */
    List<Appointment> findByAppointmentDateBetween(LocalDateTime start, LocalDateTime end);
    
    /**
     * 搜索预约
     * 
     * @param keyword 搜索关键词，可以匹配宠物名称、主人名称、服务类型等
     * @return 匹配的预约列表
     */
    List<Appointment> searchAppointments(String keyword);
    
    /**
     * 获取指定日期的预约数量
     * 
     * @param date 日期
     * @return 该日期的预约数量
     */
    long getAppointmentCountByDate(LocalDate date);
    
    /**
     * 获取最近的预约
     * 
     * @param limit 限制结果数量
     * @return 最近的预约DTO列表
     */
    List<AppointmentDTO> getRecentAppointments(int limit);
    
    /**
     * 获取今日预约
     * 
     * @return 今日预约列表
     */
    List<Appointment> findTodayAppointments();
}
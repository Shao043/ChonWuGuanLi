package com.chonwuguanli.service.impl;

import com.chonwuguanli.dto.AppointmentDTO;
import com.chonwuguanli.model.Appointment;
import com.chonwuguanli.model.Pet;
import com.chonwuguanli.repository.AppointmentRepository;
import com.chonwuguanli.repository.PetRepository;
import com.chonwuguanli.service.AppointmentService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 预约服务实现类
 * 实现预约相关的业务逻辑操作
 */
@Service
public class AppointmentServiceImpl implements AppointmentService {

    /**
     * 预约数据访问接口
     */
    private final AppointmentRepository appointmentRepository;
    
    /**
     * 宠物数据访问接口
     */
    private final PetRepository petRepository;
    
    /**
     * 构造函数，通过依赖注入方式获取所需的组件
     * 
     * @param appointmentRepository 预约数据访问接口
     * @param petRepository 宠物数据访问接口
     */
    @Autowired
    public AppointmentServiceImpl(AppointmentRepository appointmentRepository, PetRepository petRepository) {
        this.appointmentRepository = appointmentRepository;
        this.petRepository = petRepository;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<Appointment> findAll() {
        return appointmentRepository.findAll();
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Appointment findById(Integer id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("预约不存在，ID: " + id));
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<Appointment> findByPetId(Integer petId) {
        // 检查宠物是否存在
        if (!petRepository.existsById(petId)) {
            throw new EntityNotFoundException("宠物不存在，ID: " + petId);
        }
        return appointmentRepository.findByPetId(petId);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Appointment createAppointment(AppointmentDTO appointmentDTO) {
        // 查找宠物
        Pet pet = petRepository.findById(appointmentDTO.getPetId())
                .orElseThrow(() -> new EntityNotFoundException("宠物不存在，ID: " + appointmentDTO.getPetId()));
        
        // 创建预约实体
        Appointment appointment = new Appointment();
        appointment.setPet(pet);
        appointment.setServiceType(appointmentDTO.getServiceType());
        appointment.setAppointmentDate(appointmentDTO.getAppointmentDate());
        appointment.setRemarks(appointmentDTO.getRemarks());
        
        // 设置默认状态为待确认，如果DTO中指定了状态则使用指定的状态
        appointment.setStatus(appointmentDTO.getStatus() != null ? 
                appointmentDTO.getStatus() : Appointment.Status.待确认);
        
        // 保存预约
        return appointmentRepository.save(appointment);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Appointment updateAppointment(Integer id, AppointmentDTO appointmentDTO) {
        // 查找预约
        Appointment appointment = findById(id);
        
        // 如果宠物ID变更，更新宠物关联
        if (!appointment.getPet().getId().equals(appointmentDTO.getPetId())) {
            Pet newPet = petRepository.findById(appointmentDTO.getPetId())
                    .orElseThrow(() -> new EntityNotFoundException("宠物不存在，ID: " + appointmentDTO.getPetId()));
            appointment.setPet(newPet);
        }
        
        // 更新预约信息
        appointment.setServiceType(appointmentDTO.getServiceType());
        appointment.setAppointmentDate(appointmentDTO.getAppointmentDate());
        appointment.setRemarks(appointmentDTO.getRemarks());
        
        // 如果提供了状态，则更新状态
        if (appointmentDTO.getStatus() != null) {
            appointment.setStatus(appointmentDTO.getStatus());
        }
        
        // 保存更新后的预约
        return appointmentRepository.save(appointment);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Appointment updateAppointmentStatus(Integer id, Appointment.Status status) {
        // 查找预约
        Appointment appointment = findById(id);
        
        // 更新状态
        appointment.setStatus(status);
        
        // 保存更新后的预约
        return appointmentRepository.save(appointment);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void deleteAppointment(Integer id) {
        Appointment appointment = findById(id);
        appointmentRepository.delete(appointment);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<Appointment> findByStatus(Appointment.Status status) {
        return appointmentRepository.findByStatus(status);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<Appointment> findByDateTimeRange(LocalDateTime startDate, LocalDateTime endDate) {
        return appointmentRepository.findByAppointmentDateBetween(startDate, endDate);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<Appointment> findByAppointmentDate(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        return appointmentRepository.findByAppointmentDateBetween(startOfDay, endOfDay);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public long getAppointmentCountByDate(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        return appointmentRepository.countByAppointmentDateBetween(startOfDay, endOfDay);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<AppointmentDTO> getRecentAppointments(int limit) {
        // 按预约时间降序排序，获取最近的预约
        PageRequest pageRequest = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "appointmentDate"));
        List<Appointment> appointments = appointmentRepository.findAll(pageRequest).getContent();
        
        // 将Appointment实体转换为AppointmentDTO
        return appointments.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<Appointment> findTodayAppointments() {
        // 获取今天的日期
        LocalDate today = LocalDate.now();
        // 使用已有的方法查找今天的预约
        return findByAppointmentDate(today);
    }
    
    /**
     * 将Appointment实体转换为AppointmentDTO
     * 
     * @param appointment Appointment实体
     * @return AppointmentDTO
     */
    private AppointmentDTO convertToDTO(Appointment appointment) {
        AppointmentDTO dto = new AppointmentDTO();
        dto.setId(appointment.getId());
        dto.setPetId(appointment.getPet().getId());
        dto.setPetName(appointment.getPet().getName());
        dto.setServiceType(appointment.getServiceType());
        dto.setAppointmentDate(appointment.getAppointmentDate());
        dto.setStatus(appointment.getStatus());
        dto.setRemarks(appointment.getRemarks());
        
        // 添加状态相关的展示信息
        dto.setStatusText(appointment.getStatus().toString());
        
        // 根据状态设置不同的样式类型
        switch (appointment.getStatus()) {
            case 待确认:
                dto.setStatusType("warning");
                break;
            case 已确认:
                dto.setStatusType("info");
                break;
            case 已完成:
                dto.setStatusType("success");
                break;
            case 已取消:
                dto.setStatusType("danger");
                break;
            default:
                dto.setStatusType("secondary");
        }
        
        return dto;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<Appointment> findByAppointmentDateBetween(LocalDateTime start, LocalDateTime end) {
        return appointmentRepository.findByAppointmentDateBetween(start, end);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<Appointment> searchAppointments(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            // 如果关键词为空，返回所有预约
            return appointmentRepository.findAll();
        }
        
        // 搜索服务类型包含关键词的预约
        List<Appointment> byServiceType = appointmentRepository.findByServiceTypeContaining(keyword);
        
        // 搜索备注包含关键词的预约
        List<Appointment> byRemarks = appointmentRepository.findByRemarksContaining(keyword);
        
        // 搜索宠物名称包含关键词的预约
        List<Appointment> byPetName = appointmentRepository.findByPetNameContaining(keyword);
        
        // 合并结果并去重
        List<Appointment> result = new ArrayList<>(byServiceType);
        
        // 添加备注匹配的结果（如果不重复）
        for (Appointment appointment : byRemarks) {
            if (!result.contains(appointment)) {
                result.add(appointment);
            }
        }
        
        // 添加宠物名称匹配的结果（如果不重复）
        for (Appointment appointment : byPetName) {
            if (!result.contains(appointment)) {
                result.add(appointment);
            }
        }
        
        return result;
    }
} 
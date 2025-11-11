package com.chonwuguanli.service.impl;

import com.chonwuguanli.dto.HealthRecordDTO;
import com.chonwuguanli.model.HealthRecord;
import com.chonwuguanli.model.Pet;
import com.chonwuguanli.repository.HealthRecordRepository;
import com.chonwuguanli.repository.PetRepository;
import com.chonwuguanli.service.HealthRecordService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 健康记录服务实现类
 * 实现健康记录相关的业务逻辑操作
 */
@Service
public class HealthRecordServiceImpl implements HealthRecordService {

    /**
     * 健康记录数据访问接口
     */
    private final HealthRecordRepository healthRecordRepository;
    
    /**
     * 宠物数据访问接口
     */
    private final PetRepository petRepository;
    
    /**
     * 构造函数，通过依赖注入方式获取所需的组件
     * 
     * @param healthRecordRepository 健康记录数据访问接口
     * @param petRepository 宠物数据访问接口
     */
    @Autowired
    public HealthRecordServiceImpl(HealthRecordRepository healthRecordRepository, PetRepository petRepository) {
        this.healthRecordRepository = healthRecordRepository;
        this.petRepository = petRepository;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<HealthRecord> findAll() {
        return healthRecordRepository.findAll();
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public HealthRecord findById(Integer id) {
        return healthRecordRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("健康记录不存在，ID: " + id));
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<HealthRecord> findByPetId(Integer petId) {
        // 检查宠物是否存在
        if (!petRepository.existsById(petId)) {
            throw new EntityNotFoundException("宠物不存在，ID: " + petId);
        }
        return healthRecordRepository.findByPetId(petId);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public HealthRecord createHealthRecord(HealthRecordDTO healthRecordDTO) {
        // 查找宠物
        Pet pet = petRepository.findById(healthRecordDTO.getPetId())
                .orElseThrow(() -> new EntityNotFoundException("宠物不存在，ID: " + healthRecordDTO.getPetId()));
        
        // 创建健康记录实体
        HealthRecord healthRecord = new HealthRecord();
        healthRecord.setPet(pet);
        healthRecord.setRecordType(healthRecordDTO.getRecordType());
        healthRecord.setRecordDate(healthRecordDTO.getRecordDate());
        healthRecord.setDescription(healthRecordDTO.getDescription());
        healthRecord.setNextVisitDate(healthRecordDTO.getNextVisitDate());
        
        // 保存健康记录
        return healthRecordRepository.save(healthRecord);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public HealthRecord updateHealthRecord(Integer id, HealthRecordDTO healthRecordDTO) {
        // 查找健康记录
        HealthRecord healthRecord = findById(id);
        
        // 如果宠物ID变更，更新宠物关联
        if (!healthRecord.getPet().getId().equals(healthRecordDTO.getPetId())) {
            Pet newPet = petRepository.findById(healthRecordDTO.getPetId())
                    .orElseThrow(() -> new EntityNotFoundException("宠物不存在，ID: " + healthRecordDTO.getPetId()));
            healthRecord.setPet(newPet);
        }
        
        // 更新健康记录信息
        healthRecord.setRecordType(healthRecordDTO.getRecordType());
        healthRecord.setRecordDate(healthRecordDTO.getRecordDate());
        healthRecord.setDescription(healthRecordDTO.getDescription());
        healthRecord.setNextVisitDate(healthRecordDTO.getNextVisitDate());
        
        // 保存更新后的健康记录
        return healthRecordRepository.save(healthRecord);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void deleteHealthRecord(Integer id) {
        HealthRecord healthRecord = findById(id);
        healthRecordRepository.delete(healthRecord);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<HealthRecord> findByPetIdAndRecordType(Integer petId, HealthRecord.RecordType recordType) {
        // 检查宠物是否存在
        if (!petRepository.existsById(petId)) {
            throw new EntityNotFoundException("宠物不存在，ID: " + petId);
        }
        return healthRecordRepository.findByPetIdAndRecordType(petId, recordType);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<HealthRecord> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return healthRecordRepository.findByRecordDateBetween(startDate, endDate);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public long getHealthRecordCount() {
        return healthRecordRepository.count();
    }
} 
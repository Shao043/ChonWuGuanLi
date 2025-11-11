package com.chonwuguanli.service.impl;

import com.chonwuguanli.dto.OwnerDTO;
import com.chonwuguanli.model.Owner;
import com.chonwuguanli.repository.OwnerRepository;
import com.chonwuguanli.service.OwnerService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 宠物主人服务实现类
 * 实现宠物主人相关的业务逻辑操作
 */
@Service
public class OwnerServiceImpl implements OwnerService {

    /**
     * 宠物主人数据访问接口
     */
    private final OwnerRepository ownerRepository;
    
    /**
     * 构造函数，通过依赖注入方式获取所需的组件
     * 
     * @param ownerRepository 宠物主人数据访问接口
     */
    @Autowired
    public OwnerServiceImpl(OwnerRepository ownerRepository) {
        this.ownerRepository = ownerRepository;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<Owner> findAll() {
        return ownerRepository.findAll();
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Owner findById(Integer id) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("宠物主人不存在，ID: " + id));
        
        // 强制初始化宠物集合，避免懒加载异常
        if (owner.getPets() != null) {
            owner.getPets().size();
            
            // 强制初始化每个宠物的健康记录和预约记录
            owner.getPets().forEach(pet -> {
                if (pet.getHealthRecords() != null) {
                    pet.getHealthRecords().size();
                }
                if (pet.getAppointments() != null) {
                    pet.getAppointments().size();
                }
            });
        }
        
        return owner;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Owner createOwner(OwnerDTO ownerDTO) {
        // 创建宠物主人实体
        Owner owner = new Owner();
        owner.setName(ownerDTO.getName());
        owner.setPhone(ownerDTO.getPhone());
        owner.setAddress(ownerDTO.getAddress());
        owner.setEmail(ownerDTO.getEmail());
        owner.setCreateTime(LocalDateTime.now());
        owner.setPets(new ArrayList<>());
        
        // 保存宠物主人
        return ownerRepository.save(owner);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Owner updateOwner(Integer id, OwnerDTO ownerDTO) {
        // 查找宠物主人
        Owner owner = findById(id);
        
        // 更新宠物主人信息
        owner.setName(ownerDTO.getName());
        owner.setPhone(ownerDTO.getPhone());
        owner.setAddress(ownerDTO.getAddress());
        owner.setEmail(ownerDTO.getEmail());
        
        // 保存更新后的宠物主人
        return ownerRepository.save(owner);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void deleteOwner(Integer id) {
        Owner owner = findById(id);
        ownerRepository.delete(owner);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<Owner> searchOwners(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            // 如果关键词为空，返回所有宠物主人
            return ownerRepository.findAll();
        }
        
        // 按名字和电话查询
        List<Owner> byName = ownerRepository.findByNameContaining(keyword);
        List<Owner> byPhone = ownerRepository.findByPhoneContaining(keyword);
        
        // 合并结果并去重
        List<Owner> result = new ArrayList<>(byName);
        for (Owner owner : byPhone) {
            if (!result.contains(owner)) {
                result.add(owner);
            }
        }
        
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public long getOwnerCount() {
        return ownerRepository.count();
    }
} 
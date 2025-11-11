package com.chonwuguanli.service.impl;

import com.chonwuguanli.dto.PetDTO;
import com.chonwuguanli.model.Owner;
import com.chonwuguanli.model.Pet;
import com.chonwuguanli.repository.OwnerRepository;
import com.chonwuguanli.repository.PetRepository;
import com.chonwuguanli.service.PetService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 宠物服务实现类
 * 实现宠物相关的业务逻辑操作
 */
@Service
public class PetServiceImpl implements PetService {

    /**
     * 宠物数据访问接口
     */
    private final PetRepository petRepository;
    
    /**
     * 宠物主人数据访问接口
     */
    private final OwnerRepository ownerRepository;
    
    /**
     * 上传文件存储目录
     */
    @Value("${spring.servlet.multipart.location:uploads}")
    private String uploadDir;
    
    /**
     * 构造函数，通过依赖注入方式获取所需的组件
     * 
     * @param petRepository 宠物数据访问接口
     * @param ownerRepository 宠物主人数据访问接口
     */
    @Autowired
    public PetServiceImpl(PetRepository petRepository, OwnerRepository ownerRepository) {
        this.petRepository = petRepository;
        this.ownerRepository = ownerRepository;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<Pet> findAll() {
        return petRepository.findAll();
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Pet findById(Integer id) {
        return petRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("宠物不存在，ID: " + id));
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<Pet> findByOwnerId(Integer ownerId) {
        return petRepository.findByOwnerId(ownerId);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Pet createPet(PetDTO petDTO) {
        // 查找宠物主人
        Owner owner = ownerRepository.findById(petDTO.getOwnerId())
                .orElseThrow(() -> new EntityNotFoundException("宠物主人不存在，ID: " + petDTO.getOwnerId()));
        
        // 创建宠物实体
        Pet pet = new Pet();
        pet.setName(petDTO.getName());
        pet.setType(petDTO.getType());
        pet.setBreed(petDTO.getBreed());
        pet.setGender(petDTO.getGender());
        pet.setBirthDate(petDTO.getBirthDate());
        pet.setOwner(owner);
        pet.setPhotoUrl(petDTO.getPhotoUrl());
        pet.setCreateTime(LocalDateTime.now());
        pet.setHealthRecords(new ArrayList<>());
        pet.setAppointments(new ArrayList<>());
        
        // 保存宠物
        return petRepository.save(pet);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Pet updatePet(Integer id, PetDTO petDTO) {
        // 查找宠物
        Pet pet = findById(id);
        
        // 如果主人ID变更，更新主人关联
        if (!pet.getOwner().getId().equals(petDTO.getOwnerId())) {
            Owner newOwner = ownerRepository.findById(petDTO.getOwnerId())
                    .orElseThrow(() -> new EntityNotFoundException("宠物主人不存在，ID: " + petDTO.getOwnerId()));
            pet.setOwner(newOwner);
        }
        
        // 更新宠物信息
        pet.setName(petDTO.getName());
        pet.setType(petDTO.getType());
        pet.setBreed(petDTO.getBreed());
        pet.setGender(petDTO.getGender());
        pet.setBirthDate(petDTO.getBirthDate());
        if (petDTO.getPhotoUrl() != null) {
            pet.setPhotoUrl(petDTO.getPhotoUrl());
        }
        
        // 保存更新后的宠物
        return petRepository.save(pet);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void deletePet(Integer id) {
        Pet pet = findById(id);
        petRepository.delete(pet);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Pet uploadPhoto(Integer id, MultipartFile file) throws IOException {
        // 查找宠物
        Pet pet = findById(id);
        
        // 创建上传目录
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        // 生成唯一文件名
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String filename = UUID.randomUUID().toString() + fileExtension;
        
        // 保存文件
        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        // 更新宠物照片URL
        pet.setPhotoUrl("/uploads/" + filename);
        return petRepository.save(pet);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<Pet> searchPets(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            // 如果关键词为空，返回所有宠物
            return petRepository.findAll();
        }
        
        // 搜索名称包含关键词的宠物
        List<Pet> byName = petRepository.findByNameContaining(keyword);
        
        // 搜索类型包含关键词的宠物
        List<Pet> byType = petRepository.findByTypeContaining(keyword);
        
        // 搜索品种包含关键词的宠物
        List<Pet> byBreed = petRepository.findByBreedContaining(keyword);
        
        // 合并结果并去重
        List<Pet> result = new ArrayList<>(byName);
        
        // 添加类型匹配的结果（如果不重复）
        for (Pet pet : byType) {
            if (!result.contains(pet)) {
                result.add(pet);
            }
        }
        
        // 添加品种匹配的结果（如果不重复）
        for (Pet pet : byBreed) {
            if (!result.contains(pet)) {
                result.add(pet);
            }
        }
        
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public long getPetCount() {
        return petRepository.count();
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<PetDTO> getRecentPets(int limit) {
        // 按创建时间降序排序，获取最近添加的宠物
        PageRequest pageRequest = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createTime"));
        List<Pet> pets = petRepository.findAll(pageRequest).getContent();
        
        // 将Pet实体转换为PetDTO
        return pets.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    /**
     * 将Pet实体转换为PetDTO
     * 
     * @param pet Pet实体
     * @return PetDTO
     */
    private PetDTO convertToDTO(Pet pet) {
        PetDTO dto = new PetDTO();
        dto.setId(pet.getId());
        dto.setName(pet.getName());
        dto.setType(pet.getType());
        dto.setBreed(pet.getBreed());
        dto.setGender(pet.getGender());
        dto.setBirthDate(pet.getBirthDate());
        dto.setOwnerId(pet.getOwner().getId());
        dto.setOwnerName(pet.getOwner().getName());
        dto.setPhotoUrl(pet.getPhotoUrl());
        return dto;
    }
} 
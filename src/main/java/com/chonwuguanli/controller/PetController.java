package com.chonwuguanli.controller;

import com.chonwuguanli.dto.ApiResponse;
import com.chonwuguanli.dto.PetDTO;
import com.chonwuguanli.model.Pet;
import com.chonwuguanli.service.OwnerService;
import com.chonwuguanli.service.PetService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 宠物控制器
 * 处理宠物相关的Web请求
 */
@Controller
@RequestMapping("/pets")
public class PetController {
    
    /**
     * 宠物服务
     */
    private final PetService petService;
    
    /**
     * 宠物主人服务
     */
    private final OwnerService ownerService;
    
    /**
     * 构造函数，通过依赖注入方式获取所需的组件
     * 
     * @param petService 宠物服务
     * @param ownerService 宠物主人服务
     */
    @Autowired
    public PetController(PetService petService, OwnerService ownerService) {
        this.petService = petService;
        this.ownerService = ownerService;
    }
    
    /**
     * 显示宠物列表页面
     * 
     * @param model 视图模型
     * @param keyword 搜索关键词
     * @param page 页码
     * @param size 每页大小
     * @return 宠物列表页面
     */
    @GetMapping
    public String listPets(Model model, 
                           @RequestParam(required = false) String keyword,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size) {
        List<Pet> pets;
        
        // 处理分页和搜索
        if (keyword != null && !keyword.trim().isEmpty()) {
            pets = petService.searchPets(keyword);
            model.addAttribute("keyword", keyword);
        } else {
            pets = petService.findAll();
        }
        
        // TODO: 实现真正的分页功能，这里是简化版
        int totalItems = pets.size();
        int totalPages = (int) Math.ceil((double) totalItems / size);
        
        // 计算当前页的数据
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, totalItems);
        
        if (fromIndex > toIndex) {
            pets = List.of(); // 空列表
        } else {
            pets = pets.subList(fromIndex, toIndex);
        }
        
        // 分页导航
        int startPage = Math.max(0, page - 2);
        int endPage = Math.min(totalPages - 1, page + 2);
        
        // 添加模型属性
        model.addAttribute("pets", pets);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("size", size);
        model.addAttribute("startPage", startPage);
        model.addAttribute("endPage", endPage);
        
        return "pets/list";
    }
    
    /**
     * 显示宠物详情页面
     * 
     * @param id 宠物ID
     * @param model 视图模型
     * @return 宠物详情页面
     */
    @GetMapping("/{id}")
    public String viewPet(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Pet pet = petService.findById(id);
            model.addAttribute("pet", pet);
            return "pets/view";
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "宠物不存在: " + e.getMessage());
            return "redirect:/pets";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "查询宠物详情失败: " + e.getMessage());
            return "redirect:/pets";
        }
    }
    
    /**
     * 显示创建宠物表单
     * 
     * @param model 视图模型
     * @return 创建宠物表单页面
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("petDTO", new PetDTO());
        model.addAttribute("owners", ownerService.findAll());
        model.addAttribute("genders", Pet.Gender.values());
        model.addAttribute("isEdit", false);
        return "pets/form";
    }
    
    /**
     * 处理创建宠物请求
     * 
     * @param petDTO 宠物DTO
     * @param bindingResult 绑定结果
     * @param photo 宠物照片
     * @param redirectAttributes 重定向属性
     * @return 重定向到宠物列表
     */
    @PostMapping
    public String createPet(@Valid @ModelAttribute("petDTO") PetDTO petDTO,
                           BindingResult bindingResult,
                           @RequestParam(required = false) MultipartFile photo,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("owners", ownerService.findAll());
            model.addAttribute("genders", Pet.Gender.values());
            model.addAttribute("isEdit", false);
            return "pets/form";
        }
        
        try {
            // 创建宠物
            Pet pet = petService.createPet(petDTO);
            
            // 如果提供了照片，上传照片
            if (photo != null && !photo.isEmpty()) {
                petService.uploadPhoto(pet.getId(), photo);
            }
            
            redirectAttributes.addFlashAttribute("successMessage", "宠物创建成功");
            return "redirect:/pets";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "创建宠物失败: " + e.getMessage());
            model.addAttribute("owners", ownerService.findAll());
            model.addAttribute("genders", Pet.Gender.values());
            model.addAttribute("isEdit", false);
            return "pets/form";
        }
    }
    
    /**
     * 显示编辑宠物表单
     * 
     * @param id 宠物ID
     * @param model 视图模型
     * @return 编辑宠物表单页面
     */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        Pet pet = petService.findById(id);
        
        // 创建PetDTO
        PetDTO petDTO = new PetDTO();
        petDTO.setId(pet.getId());
        petDTO.setName(pet.getName());
        petDTO.setType(pet.getType());
        petDTO.setBreed(pet.getBreed());
        petDTO.setGender(pet.getGender());
        petDTO.setBirthDate(pet.getBirthDate());
        petDTO.setOwnerId(pet.getOwner().getId());
        petDTO.setPhotoUrl(pet.getPhotoUrl());
        
        model.addAttribute("petDTO", petDTO);
        model.addAttribute("owners", ownerService.findAll());
        model.addAttribute("genders", Pet.Gender.values());
        model.addAttribute("isEdit", true);
        
        return "pets/form";
    }
    
    /**
     * 处理更新宠物请求
     * 
     * @param id 宠物ID
     * @param petDTO 宠物DTO
     * @param bindingResult 绑定结果
     * @param photo 宠物照片
     * @param model 视图模型
     * @param redirectAttributes 重定向属性
     * @return 重定向到宠物列表
     */
    @PostMapping("/{id}")
    public String updatePet(@PathVariable Integer id,
                           @Valid @ModelAttribute("petDTO") PetDTO petDTO,
                           BindingResult bindingResult,
                           @RequestParam(required = false) MultipartFile photo,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("owners", ownerService.findAll());
            model.addAttribute("genders", Pet.Gender.values());
            model.addAttribute("isEdit", true);
            return "pets/form";
        }
        
        try {
            // 更新宠物
            Pet pet = petService.updatePet(id, petDTO);
            
            // 如果提供了新照片，上传照片
            if (photo != null && !photo.isEmpty()) {
                petService.uploadPhoto(id, photo);
            }
            
            redirectAttributes.addFlashAttribute("successMessage", "宠物更新成功");
            return "redirect:/pets";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "更新宠物失败: " + e.getMessage());
            model.addAttribute("owners", ownerService.findAll());
            model.addAttribute("genders", Pet.Gender.values());
            model.addAttribute("isEdit", true);
            return "pets/form";
        }
    }
    
    // 统一处理删除宠物的方法，支持路径和参数两种方式传递ID
    @PostMapping(value = {"/{id}/delete", "/delete"})
    public String deletePet(@PathVariable(required = false) Integer id,
                           @RequestParam(required = false) Integer petId,
                           RedirectAttributes redirectAttributes) {
        // 获取宠物ID，优先使用路径参数
        Integer petIdToDelete = id != null ? id : petId;
        
        if (petIdToDelete == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "删除失败：未提供宠物ID");
            return "redirect:/pets";
        }
        
        try {
            petService.deletePet(petIdToDelete);
            redirectAttributes.addFlashAttribute("successMessage", "宠物删除成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "删除宠物失败: " + e.getMessage());
        }
        return "redirect:/pets";
    }
} 
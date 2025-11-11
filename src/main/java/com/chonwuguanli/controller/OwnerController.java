package com.chonwuguanli.controller;

import com.chonwuguanli.dto.ApiResponse;
import com.chonwuguanli.dto.OwnerDTO;
import com.chonwuguanli.model.Owner;
import com.chonwuguanli.service.OwnerService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * 宠物主人控制器
 * 处理宠物主人的Web界面和API请求
 */
@Controller
@RequestMapping("/owners")
public class
OwnerController {
    
    private final OwnerService ownerService;
    
    @Autowired
    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }
    
    // === Web界面请求处理 ===
    
    /**
     * 显示宠物主人列表页面
     */
    @GetMapping
    public String listOwners(@RequestParam(required = false) String keyword, Model model) {
        List<Owner> owners;
        if (keyword != null && !keyword.trim().isEmpty()) {
            // 如果提供了搜索关键词，执行搜索
            owners = ownerService.searchOwners(keyword);
            model.addAttribute("keyword", keyword);
        } else {
            // 否则获取所有宠物主人
            owners = ownerService.findAll();
        }
        model.addAttribute("owners", owners);
        return "owners/list";
    }
    
    /**
     * 显示宠物主人详情页面
     */
    @GetMapping("/{id}")
    public String viewOwner(@PathVariable Integer id, Model model) {
        try {
            Owner owner = ownerService.findById(id);
            model.addAttribute("owner", owner);
            
            // 添加统计信息
            int healthRecordCount = 0;
            int appointmentCount = 0;
            
            // 如果有宠物，则统计其健康记录和预约记录数量
            if (owner.getPets() != null) {
                for (var pet : owner.getPets()) {
                    if (pet.getHealthRecords() != null) {
                        healthRecordCount += pet.getHealthRecords().size();
                    }
                    if (pet.getAppointments() != null) {
                        appointmentCount += pet.getAppointments().size();
                    }
                }
            }
            
            model.addAttribute("healthRecordCount", healthRecordCount);
            model.addAttribute("appointmentCount", appointmentCount);
            
            return "owners/view";
        } catch (Exception e) {
            return "redirect:/owners?error=Owner not found: " + e.getMessage();
        }
    }
    
    /**
     * 显示创建宠物主人表单
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        if (!model.containsAttribute("owner")) {
            model.addAttribute("owner", new OwnerDTO());
        }
        model.addAttribute("isNew", true);
        return "owners/form";
    }
    
    /**
     * 处理创建宠物主人请求
     */
    @PostMapping("/new")
    public String createOwner(@Valid @ModelAttribute("owner") OwnerDTO ownerDTO,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.owner", bindingResult);
            redirectAttributes.addFlashAttribute("owner", ownerDTO);
            return "redirect:/owners/new";
        }
        
        ownerService.createOwner(ownerDTO);
        return "redirect:/owners";
    }
    
    /**
     * 显示编辑宠物主人表单
     */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        try {
            Owner owner = ownerService.findById(id);
            OwnerDTO ownerDTO = new OwnerDTO();
            ownerDTO.setName(owner.getName());
            ownerDTO.setPhone(owner.getPhone());
            ownerDTO.setEmail(owner.getEmail());
            ownerDTO.setAddress(owner.getAddress());
            
            model.addAttribute("owner", ownerDTO);
            model.addAttribute("ownerId", id);
            model.addAttribute("isNew", false);
            return "owners/form";
        } catch (Exception e) {
            return "redirect:/owners?error=Owner not found";
        }
    }
    
    /**
     * 处理更新宠物主人请求
     */
    @PostMapping("/{id}/edit")
    public String updateOwner(@PathVariable Integer id,
                             @Valid @ModelAttribute("owner") OwnerDTO ownerDTO,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.owner", bindingResult);
            redirectAttributes.addFlashAttribute("owner", ownerDTO);
            return "redirect:/owners/" + id + "/edit";
        }
        
        try {
            ownerService.updateOwner(id, ownerDTO);
            return "redirect:/owners/" + id;
        } catch (Exception e) {
            return "redirect:/owners?error=Failed to update owner";
        }
    }
    
    /**
     * 处理删除宠物主人请求
     */
    @PostMapping("/{id}/delete")
    public String deleteOwner(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            ownerService.deleteOwner(id);
            redirectAttributes.addFlashAttribute("successMessage", "宠物主人删除成功");
            return "redirect:/owners";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "删除宠物主人失败");
            return "redirect:/owners";
        }
    }
    
    // === API请求处理 ===
    
    /**
     * API: 获取所有宠物主人
     */
    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<ApiResponse<List<Owner>>> getAllOwners() {
        List<Owner> owners = ownerService.findAll();
        return ResponseEntity.ok(ApiResponse.success(owners));
    }
    
    /**
     * API: 根据ID获取宠物主人
     */
    @GetMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Owner>> getOwnerById(@PathVariable Integer id) {
        try {
            Owner owner = ownerService.findById(id);
            return ResponseEntity.ok(ApiResponse.success(owner));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * API: 创建宠物主人
     */
    @PostMapping("/api")
    @ResponseBody
    public ResponseEntity<ApiResponse<Owner>> createOwnerApi(@Valid @RequestBody OwnerDTO ownerDTO) {
        Owner createdOwner = ownerService.createOwner(ownerDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("宠物主人创建成功", createdOwner));
    }
    
    /**
     * API: 更新宠物主人
     */
    @PutMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Owner>> updateOwnerApi(
            @PathVariable Integer id, 
            @Valid @RequestBody OwnerDTO ownerDTO) {
        try {
            Owner updatedOwner = ownerService.updateOwner(id, ownerDTO);
            return ResponseEntity.ok(ApiResponse.success("宠物主人更新成功", updatedOwner));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * API: 删除宠物主人
     */
    @DeleteMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Void>> deleteOwnerApi(@PathVariable Integer id) {
        try {
            ownerService.deleteOwner(id);
            return ResponseEntity.ok(ApiResponse.success("宠物主人删除成功", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * API: 搜索宠物主人
     */
    @GetMapping("/api/search")
    @ResponseBody
    public ResponseEntity<ApiResponse<List<Owner>>> searchOwners(@RequestParam(required = false) String keyword) {
        List<Owner> owners = ownerService.searchOwners(keyword);
        return ResponseEntity.ok(ApiResponse.success(owners));
    }
} 
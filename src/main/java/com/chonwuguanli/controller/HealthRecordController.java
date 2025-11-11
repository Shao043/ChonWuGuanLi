package com.chonwuguanli.controller;

import com.chonwuguanli.dto.ApiResponse;
import com.chonwuguanli.dto.HealthRecordDTO;
import com.chonwuguanli.model.HealthRecord;
import com.chonwuguanli.model.Pet;
import com.chonwuguanli.service.HealthRecordService;
import com.chonwuguanli.service.PetService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * 健康记录控制器
 * 处理健康记录的Web界面和API请求
 */
@Controller
@RequestMapping("/health-records")
public class HealthRecordController {
    
    private final HealthRecordService healthRecordService;
    private final PetService petService;
    
    @Autowired
    public HealthRecordController(HealthRecordService healthRecordService, PetService petService) {
        this.healthRecordService = healthRecordService;
        this.petService = petService;
    }
    
    // === Web界面请求处理 ===
    
    /**
     * 显示健康记录列表页面
     */
    @GetMapping
    public String listHealthRecords(Model model) {
        List<HealthRecord> healthRecords = healthRecordService.findAll();
        model.addAttribute("healthRecords", healthRecords);
        return "health-records/list";
    }
    
    /**
     * 显示健康记录详情页面
     */
    @GetMapping("/{id}")
    public String viewHealthRecord(@PathVariable Integer id, Model model) {
        try {
            HealthRecord healthRecord = healthRecordService.findById(id);
            model.addAttribute("healthRecord", healthRecord);
            return "health-records/view";
        } catch (Exception e) {
            return "redirect:/health-records?error=Health record not found";
        }
    }
    
    /**
     * 显示创建健康记录表单
     */
    @GetMapping("/new")
    public String showCreateForm(@RequestParam(required = false) Integer petId, Model model) {
        if (!model.containsAttribute("healthRecord")) {
            HealthRecordDTO healthRecordDTO = new HealthRecordDTO();
            if (petId != null) {
                healthRecordDTO.setPetId(petId);
            }
            model.addAttribute("healthRecord", healthRecordDTO);
        }
        
        // 添加所有宠物列表，用于选择
        List<Pet> pets = petService.findAll();
        model.addAttribute("pets", pets);
        
        // 添加记录类型列表，用于选择
        List<HealthRecord.RecordType> recordTypes = Arrays.asList(HealthRecord.RecordType.values());
        model.addAttribute("recordTypes", recordTypes);
        
        model.addAttribute("isNew", true);
        return "health-records/form";
    }
    
    /**
     * 处理创建健康记录请求
     */
    @PostMapping("/new")
    public String createHealthRecord(@Valid @ModelAttribute("healthRecord") HealthRecordDTO healthRecordDTO,
                                    BindingResult bindingResult,
                                    RedirectAttributes redirectAttributes,
                                    Model model) {
        if (bindingResult.hasErrors()) {
            List<Pet> pets = petService.findAll();
            model.addAttribute("pets", pets);
            List<HealthRecord.RecordType> recordTypes = Arrays.asList(HealthRecord.RecordType.values());
            model.addAttribute("recordTypes", recordTypes);
            model.addAttribute("isNew", true);
            return "health-records/form";
        }
        
        try {
            HealthRecord healthRecord = healthRecordService.createHealthRecord(healthRecordDTO);
            return "redirect:/health-records/" + healthRecord.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "创建健康记录失败: " + e.getMessage());
            redirectAttributes.addFlashAttribute("healthRecord", healthRecordDTO);
            return "redirect:/health-records/new";
        }
    }
    
    /**
     * 显示编辑健康记录表单
     */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        try {
            HealthRecord healthRecord = healthRecordService.findById(id);
            
            // 创建DTO并填充数据
            HealthRecordDTO healthRecordDTO = new HealthRecordDTO();
            healthRecordDTO.setPetId(healthRecord.getPet().getId());
            healthRecordDTO.setRecordType(healthRecord.getRecordType());
            healthRecordDTO.setRecordDate(healthRecord.getRecordDate());
            healthRecordDTO.setDescription(healthRecord.getDescription());
            healthRecordDTO.setNextVisitDate(healthRecord.getNextVisitDate());
            
            model.addAttribute("healthRecord", healthRecordDTO);
            model.addAttribute("healthRecordId", id);
            
            List<Pet> pets = petService.findAll();
            model.addAttribute("pets", pets);
            List<HealthRecord.RecordType> recordTypes = Arrays.asList(HealthRecord.RecordType.values());
            model.addAttribute("recordTypes", recordTypes);
            
            model.addAttribute("isNew", false);
            return "health-records/form";
        } catch (Exception e) {
            return "redirect:/health-records?error=Health record not found";
        }
    }
    
    /**
     * 处理更新健康记录请求
     */
    @PostMapping("/{id}/edit")
    public String updateHealthRecord(@PathVariable Integer id,
                                    @Valid @ModelAttribute("healthRecord") HealthRecordDTO healthRecordDTO,
                                    BindingResult bindingResult,
                                    RedirectAttributes redirectAttributes,
                                    Model model) {
        if (bindingResult.hasErrors()) {
            List<Pet> pets = petService.findAll();
            model.addAttribute("pets", pets);
            List<HealthRecord.RecordType> recordTypes = Arrays.asList(HealthRecord.RecordType.values());
            model.addAttribute("recordTypes", recordTypes);
            model.addAttribute("healthRecordId", id);
            model.addAttribute("isNew", false);
            return "health-records/form";
        }
        
        try {
            healthRecordService.updateHealthRecord(id, healthRecordDTO);
            return "redirect:/health-records/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "更新健康记录失败: " + e.getMessage());
            return "redirect:/health-records/" + id + "/edit";
        }
    }
    
    /**
     * 处理删除健康记录请求
     */
    @PostMapping("/{id}/delete")
    public String deleteHealthRecord(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            HealthRecord healthRecord = healthRecordService.findById(id);
            Integer petId = healthRecord.getPet().getId();
            
            healthRecordService.deleteHealthRecord(id);
            redirectAttributes.addFlashAttribute("successMessage", "健康记录删除成功");
            
            return "redirect:/pets/" + petId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "删除健康记录失败: " + e.getMessage());
            return "redirect:/health-records";
        }
    }
    
    /**
     * 根据宠物ID查看健康记录
     */
    @GetMapping("/pet/{petId}")
    public String getHealthRecordsByPetId(@PathVariable Integer petId, Model model) {
        try {
            Pet pet = petService.findById(petId);
            List<HealthRecord> healthRecords = healthRecordService.findByPetId(petId);
            
            model.addAttribute("pet", pet);
            model.addAttribute("healthRecords", healthRecords);
            return "health-records/pet-records";
        } catch (EntityNotFoundException e) {
            // 记录错误日志
            System.err.println("访问宠物健康记录失败: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/pets?error=Pet not found";
        } catch (Exception e) {
            // 记录未预期的错误
            System.err.println("访问宠物健康记录时发生未预期错误: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/pets?error=Error accessing pet records";
        }
    }
    
    // === API请求处理 ===
    
    /**
     * API: 获取所有健康记录
     */
    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<ApiResponse<List<HealthRecord>>> getAllHealthRecords() {
        List<HealthRecord> records = healthRecordService.findAll();
        return ResponseEntity.ok(ApiResponse.success(records));
    }
    
    /**
     * API: 根据ID获取健康记录
     */
    @GetMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<HealthRecord>> getHealthRecordById(@PathVariable Integer id) {
        try {
            HealthRecord record = healthRecordService.findById(id);
            return ResponseEntity.ok(ApiResponse.success(record));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * API: 创建健康记录
     */
    @PostMapping("/api")
    @ResponseBody
    public ResponseEntity<ApiResponse<HealthRecord>> createHealthRecordApi(@Valid @RequestBody HealthRecordDTO healthRecordDTO) {
        try {
            HealthRecord createdRecord = healthRecordService.createHealthRecord(healthRecordDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("健康记录创建成功", createdRecord));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * API: 更新健康记录
     */
    @PutMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<HealthRecord>> updateHealthRecordApi(@PathVariable Integer id, 
                                                                         @Valid @RequestBody HealthRecordDTO healthRecordDTO) {
        try {
            HealthRecord updatedRecord = healthRecordService.updateHealthRecord(id, healthRecordDTO);
            return ResponseEntity.ok(ApiResponse.success("健康记录更新成功", updatedRecord));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * API: 删除健康记录
     */
    @DeleteMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Void>> deleteHealthRecordApi(@PathVariable Integer id) {
        try {
            healthRecordService.deleteHealthRecord(id);
            return ResponseEntity.ok(ApiResponse.success("健康记录删除成功", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
} 
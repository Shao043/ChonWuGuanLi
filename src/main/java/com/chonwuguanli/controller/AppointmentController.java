package com.chonwuguanli.controller;

import com.chonwuguanli.dto.ApiResponse;
import com.chonwuguanli.dto.AppointmentDTO;
import com.chonwuguanli.model.Appointment;
import com.chonwuguanli.model.Pet;
import com.chonwuguanli.service.AppointmentService;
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
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 预约控制器
 * 处理预约服务的Web界面和API请求
 */
@Controller
@RequestMapping("/appointments")
public class AppointmentController {
    
    private final AppointmentService appointmentService;
    private final PetService petService;
    
    @Autowired
    public AppointmentController(AppointmentService appointmentService, PetService petService) {
        this.appointmentService = appointmentService;
        this.petService = petService;
    }

    // === Web界面请求处理 ===
    
    /**
     * 显示预约列表页面
     */
    @GetMapping
    public String listAppointments(@RequestParam(required = false) String keyword, Model model) {
        List<Appointment> appointments;
        if (keyword != null && !keyword.trim().isEmpty()) {
            appointments = appointmentService.searchAppointments(keyword);
            model.addAttribute("keyword", keyword);
        } else {
            appointments = appointmentService.findAll();
        }
        model.addAttribute("appointments", appointments);
        return "appointments/list";
    }
    
    /**
     * 显示预约详情页面
     */
    @GetMapping("/{id}")
    public String viewAppointment(@PathVariable Integer id, Model model) {
        try {
            Appointment appointment = appointmentService.findById(id);
            model.addAttribute("appointment", appointment);
            return "appointments/view";
        } catch (Exception e) {
            return "redirect:/appointments?error=Appointment not found";
        }
    }
    
    /**
     * 显示创建预约表单
     */
    @GetMapping("/new")
    public String showCreateForm(@RequestParam(required = false) Integer petId, Model model) {
        if (!model.containsAttribute("appointment")) {
            AppointmentDTO appointmentDTO = new AppointmentDTO();
            if (petId != null) {
                appointmentDTO.setPetId(petId);
            }
            model.addAttribute("appointment", appointmentDTO);
        }
        
        List<Pet> pets = petService.findAll();
        model.addAttribute("pets", pets);
        model.addAttribute("serviceTypes", Arrays.asList("体检", "疫苗", "洗澡", "美容", "手术", "寄养", "其他"));
        model.addAttribute("statusOptions", Appointment.Status.values());
        model.addAttribute("isNew", true);
        model.addAttribute("today", LocalDate.now());
        return "appointments/form";
    }
    
    /**
     * 处理创建预约请求
     */
    @PostMapping("/new")
    public String createAppointment(@Valid @ModelAttribute("appointment") AppointmentDTO appointmentDTO,
                                   BindingResult bindingResult,
                                   RedirectAttributes redirectAttributes,
                                   Model model) {
        if (bindingResult.hasErrors()) {
            List<Pet> pets = petService.findAll();
            model.addAttribute("pets", pets);
            model.addAttribute("serviceTypes", Arrays.asList("体检", "疫苗", "洗澡", "美容", "手术", "寄养", "其他"));
            model.addAttribute("statusOptions", Appointment.Status.values());
            model.addAttribute("isNew", true);
            model.addAttribute("today", LocalDate.now());
            return "appointments/form";
        }
        
        try {
            Appointment appointment = appointmentService.createAppointment(appointmentDTO);
            return "redirect:/appointments/" + appointment.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "创建预约失败: " + e.getMessage());
            redirectAttributes.addFlashAttribute("appointment", appointmentDTO);
            return "redirect:/appointments/new";
        }
    }
    
    /**
     * 显示编辑预约表单
     */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        try {
            Appointment appointment = appointmentService.findById(id);
            
            AppointmentDTO appointmentDTO = new AppointmentDTO();
            appointmentDTO.setPetId(appointment.getPet().getId());
            appointmentDTO.setServiceType(appointment.getServiceType());
            appointmentDTO.setAppointmentDate(appointment.getAppointmentDate());
            appointmentDTO.setStatus(appointment.getStatus());
            appointmentDTO.setRemarks(appointment.getRemarks());
            
            model.addAttribute("appointment", appointmentDTO);
            model.addAttribute("appointmentId", id);
            model.addAttribute("pets", petService.findAll());
            model.addAttribute("serviceTypes", Arrays.asList("体检", "疫苗", "洗澡", "美容", "手术", "寄养", "其他"));
            model.addAttribute("statusOptions", Appointment.Status.values());
            model.addAttribute("isNew", false);
            model.addAttribute("today", LocalDate.now());
            
            return "appointments/form";
        } catch (Exception e) {
            return "redirect:/appointments?error=Appointment not found";
        }
    }
    
    /**
     * 处理更新预约请求
     */
    @PostMapping("/{id}/edit")
    public String updateAppointment(@PathVariable Integer id,
                                   @Valid @ModelAttribute("appointment") AppointmentDTO appointmentDTO,
                                   BindingResult bindingResult,
                                   RedirectAttributes redirectAttributes,
                                   Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pets", petService.findAll());
            model.addAttribute("serviceTypes", Arrays.asList("体检", "疫苗", "洗澡", "美容", "手术", "寄养", "其他"));
            model.addAttribute("statusOptions", Appointment.Status.values());
            model.addAttribute("appointmentId", id);
            model.addAttribute("isNew", false);
            model.addAttribute("today", LocalDate.now());
            return "appointments/form";
        }
        
        try {
            appointmentService.updateAppointment(id, appointmentDTO);
            return "redirect:/appointments/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "更新预约失败: " + e.getMessage());
            return "redirect:/appointments/" + id + "/edit";
        }
    }
    
    /**
     * 处理删除预约请求
     */
    @PostMapping("/{id}/delete")
    public String deleteAppointment(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            Appointment appointment = appointmentService.findById(id);
            Integer petId = appointment.getPet().getId();
            
            appointmentService.deleteAppointment(id);
            redirectAttributes.addFlashAttribute("successMessage", "预约删除成功");
            
            return "redirect:/pets/" + petId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "删除预约失败: " + e.getMessage());
            return "redirect:/appointments";
        }
    }
    
    /**
     * 更新预约状态
     */
    @PostMapping("/{id}/status")
    public String updateAppointmentStatus(@PathVariable Integer id, 
                                        @RequestParam Appointment.Status status,
                                        RedirectAttributes redirectAttributes) {
        try {
            appointmentService.updateAppointmentStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "预约状态已更新");
            return "redirect:/appointments/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "更新预约状态失败: " + e.getMessage());
            return "redirect:/appointments/" + id;
        }
    }
    
    /**
     * 根据宠物ID查看预约
     */
    @GetMapping("/pet/{petId}")
    public String getAppointmentsByPetId(@PathVariable Integer petId, Model model) {
        try {
            Pet pet = petService.findById(petId);
            List<Appointment> appointments = appointmentService.findByPetId(petId);
            
            model.addAttribute("pet", pet);
            model.addAttribute("appointments", appointments);
            return "appointments/pet-appointments";
        } catch (Exception e) {
            return "redirect:/pets?error=Pet not found";
        }
    }
    
    /**
     * 显示今日预约页面
     */
    @GetMapping("/today")
    public String getTodayAppointments(Model model) {
        List<Appointment> appointments = appointmentService.findTodayAppointments();
        model.addAttribute("appointments", appointments);
        model.addAttribute("today", LocalDate.now());
        return "appointments/daily";
    }
    
    // === API请求处理 ===
    
    /**
     * API: 获取所有预约
     */
    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<ApiResponse<List<Appointment>>> getAllAppointments() {
        List<Appointment> appointments = appointmentService.findAll();
        return ResponseEntity.ok(ApiResponse.success(appointments));
    }
    
    /**
     * API: 根据ID获取预约
     */
    @GetMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Appointment>> getAppointmentById(@PathVariable Integer id) {
        try {
            Appointment appointment = appointmentService.findById(id);
            return ResponseEntity.ok(ApiResponse.success(appointment));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * API: 创建预约
     */
    @PostMapping("/api")
    @ResponseBody
    public ResponseEntity<ApiResponse<Appointment>> createAppointmentApi(@Valid @RequestBody AppointmentDTO appointmentDTO) {
        try {
            Appointment createdAppointment = appointmentService.createAppointment(appointmentDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("预约创建成功", createdAppointment));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * API: 更新预约
     */
    @PutMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Appointment>> updateAppointmentApi(@PathVariable Integer id, 
                                                                      @Valid @RequestBody AppointmentDTO appointmentDTO) {
        try {
            Appointment updatedAppointment = appointmentService.updateAppointment(id, appointmentDTO);
            return ResponseEntity.ok(ApiResponse.success("预约更新成功", updatedAppointment));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * API: 删除预约
     */
    @DeleteMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<ApiResponse<Void>> deleteAppointmentApi(@PathVariable Integer id) {
        try {
            appointmentService.deleteAppointment(id);
            return ResponseEntity.ok(ApiResponse.success("预约删除成功", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
} 
package com.chonwuguanli.controller;

import com.chonwuguanli.dto.AppointmentDTO;
import com.chonwuguanli.dto.PetDTO;
import com.chonwuguanli.service.AppointmentService;
import com.chonwuguanli.service.HealthRecordService;
import com.chonwuguanli.service.OwnerService;
import com.chonwuguanli.service.PetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.List;

/**
 * 仪表盘控制器
 * 处理仪表盘页面的访问
 */
@Controller
public class DashboardController {

    private final OwnerService ownerService;
    private final PetService petService;
    private final AppointmentService appointmentService;
    private final HealthRecordService healthRecordService;

    @Autowired
    public DashboardController(OwnerService ownerService, PetService petService, 
                             AppointmentService appointmentService, HealthRecordService healthRecordService) {
        this.ownerService = ownerService;
        this.petService = petService;
        this.appointmentService = appointmentService;
        this.healthRecordService = healthRecordService;
    }

    /**
     * 显示仪表盘页面
     * 
     * @param model 视图模型
     * @param authentication 当前认证信息
     * @return 仪表盘页面视图
     */
    @GetMapping("/dashboard")
    public String showDashboard(Model model, Authentication authentication) {
        if (authentication != null) {
            model.addAttribute("username", authentication.getName());
        }
        
        // 获取宠物主人数量
        long ownerCount = ownerService.getOwnerCount();
        model.addAttribute("ownerCount", ownerCount);
        
        // 获取宠物数量
        long petCount = petService.getPetCount();
        model.addAttribute("petCount", petCount);
        
        // 获取今日预约数量
        LocalDate today = LocalDate.now();
        long todayAppointmentCount = appointmentService.getAppointmentCountByDate(today);
        model.addAttribute("todayAppointmentCount", todayAppointmentCount);
        
        // 获取健康记录数量
        long healthRecordCount = healthRecordService.getHealthRecordCount();
        model.addAttribute("healthRecordCount", healthRecordCount);
        
        // 获取最近预约
        List<AppointmentDTO> recentAppointments = appointmentService.getRecentAppointments(5);
        model.addAttribute("recentAppointments", recentAppointments);
        
        // 获取最近添加的宠物
        List<PetDTO> recentPets = petService.getRecentPets(5);
        model.addAttribute("recentPets", recentPets);
        
        return "dashboard";
    }
} 
package com.chonwuguanli.controller;

import com.chonwuguanli.dto.ApiResponse;
import com.chonwuguanli.dto.ProfileDTO;
import com.chonwuguanli.model.User;
import com.chonwuguanli.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;

    @Autowired
    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    // === Web界面请求处理 ===
    
    @GetMapping
    public String showProfile(Authentication authentication, Model model) {
        if (authentication == null) {
            return "redirect:/login";
        }
        
        User user = userService.findByUsername(authentication.getName());
        model.addAttribute("user", user);
        
        if (!model.containsAttribute("profileDTO")) {
            ProfileDTO profileDTO = new ProfileDTO();
            profileDTO.setRealName(user.getRealName());
            profileDTO.setEmail(user.getEmail());
            profileDTO.setPhone(user.getPhone());
            profileDTO.setBio(user.getBio());
            model.addAttribute("profileDTO", profileDTO);
        }
        
        return "profile";
    }
    
    @PostMapping("/update")
    public String updateProfile(
            Authentication authentication,
            @Valid @ModelAttribute("profileDTO") ProfileDTO profileDTO,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        
        if (authentication == null) {
            return "redirect:/login";
        }
        
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.profileDTO", bindingResult);
            redirectAttributes.addFlashAttribute("profileDTO", profileDTO);
            return "redirect:/profile";
        }
        
        try {
            userService.updateProfile(authentication.getName(), profileDTO);
            redirectAttributes.addFlashAttribute("successMessage", "个人资料更新成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "个人资料更新失败：" + e.getMessage());
        }
        
        return "redirect:/profile";
    }
    
    @PostMapping("/avatar")
    public String uploadAvatar(
            Authentication authentication,
            @RequestParam("avatar") MultipartFile avatar,
            RedirectAttributes redirectAttributes) {
        
        if (authentication == null) {
            return "redirect:/login";
        }
        
        if (avatar == null || avatar.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "请选择要上传的头像");
            return "redirect:/profile";
        }
        
        // 验证文件类型
        String contentType = avatar.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            redirectAttributes.addFlashAttribute("errorMessage", "只能上传图片文件");
            return "redirect:/profile";
        }
        
        try {
            userService.uploadAvatar(authentication.getName(), avatar);
            redirectAttributes.addFlashAttribute("successMessage", "头像上传成功");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "头像上传失败：" + e.getMessage());
        }
        
        return "redirect:/profile";
    }
    
    @PostMapping("/change-password")
    public String changePassword(
            Authentication authentication,
            @RequestParam String oldPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            RedirectAttributes redirectAttributes) {
        
        if (authentication == null) {
            return "redirect:/login";
        }
        
        // 验证输入
        if (oldPassword == null || oldPassword.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "请输入原密码");
            return "redirect:/profile";
        }
        
        if (newPassword == null || newPassword.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "请输入新密码");
            return "redirect:/profile";
        }
        
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMessage", "两次输入的新密码不一致");
            return "redirect:/profile";
        }
        
        if (newPassword.length() < 6) {
            redirectAttributes.addFlashAttribute("errorMessage", "密码长度必须大于等于6位");
            return "redirect:/profile";
        }
        
        try {
            userService.changePassword(authentication.getName(), oldPassword, newPassword);
            redirectAttributes.addFlashAttribute("successMessage", "密码修改成功");
        } catch (BadCredentialsException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "原密码不正确");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "密码修改失败：" + e.getMessage());
        }
        
        return "redirect:/profile";
    }
    
    // === API请求处理 ===
    
    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<ApiResponse<User>> getProfile(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("未登录"));
        }
        
        try {
            User user = userService.findByUsername(authentication.getName());
            return ResponseEntity.ok(ApiResponse.success(user));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取个人资料失败：" + e.getMessage()));
        }
    }
    
    @PutMapping("/api")
    @ResponseBody
    public ResponseEntity<ApiResponse<User>> updateProfileApi(
            Authentication authentication,
            @Valid @RequestBody ProfileDTO profileDTO) {
        
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("未登录"));
        }
        
        try {
            User user = userService.updateProfile(authentication.getName(), profileDTO);
            return ResponseEntity.ok(ApiResponse.success("个人资料更新成功", user));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("个人资料更新失败：" + e.getMessage()));
        }
    }
    
    @PostMapping(value = "/api/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseBody
    public ResponseEntity<ApiResponse<User>> uploadAvatarApi(
            Authentication authentication,
            @RequestParam("avatar") MultipartFile avatar) {
        
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("未登录"));
        }
        
        if (avatar == null || avatar.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("请选择要上传的头像"));
        }
        
        // 验证文件类型
        String contentType = avatar.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("只能上传图片文件"));
        }
        
        try {
            User user = userService.uploadAvatar(authentication.getName(), avatar);
            return ResponseEntity.ok(ApiResponse.success("头像上传成功", user));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("头像上传失败：" + e.getMessage()));
        }
    }
    
    @PostMapping("/api/change-password")
    @ResponseBody
    public ResponseEntity<ApiResponse<Void>> changePasswordApi(
            Authentication authentication,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("未登录"));
        }
        
        try {
            userService.changePassword(authentication.getName(), oldPassword, newPassword);
            return ResponseEntity.ok(ApiResponse.success("密码修改成功", null));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("原密码不正确"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("密码修改失败：" + e.getMessage()));
        }
    }
} 
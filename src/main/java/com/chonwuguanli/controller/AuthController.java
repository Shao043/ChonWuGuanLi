package com.chonwuguanli.controller;

import com.chonwuguanli.dto.ApiResponse;
import com.chonwuguanli.dto.UserLoginRequest;
import com.chonwuguanli.dto.UserRegisterRequest;
import com.chonwuguanli.model.User;
import com.chonwuguanli.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 认证控制器
 * 处理用户登录、注册等功能
 */
@Controller
public class AuthController {
    
    private final UserService userService;
    
    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }
    
    /**
     * 显示登录页面
     * 
     * @return 登录页面视图
     */
    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    /**
     * 显示注册页面
     * 
     * @param model 视图模型
     * @return 注册页面视图
     */
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        if (!model.containsAttribute("user")) {
            model.addAttribute("user", new UserRegisterRequest());
        }
        return "register";
    }
    
    /**
     * 处理用户注册请求
     * 
     * @param userRegisterRequest 用户注册请求对象
     * @param bindingResult 绑定结果对象
     * @param redirectAttributes 重定向属性
     * @return 重定向到登录页面或返回注册页面（如果有错误）
     */
    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") UserRegisterRequest userRegisterRequest,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        // 验证确认密码是否一致
        if (!userRegisterRequest.getPassword().equals(userRegisterRequest.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "error.user", "两次输入的密码不匹配");
        }

        // 验证用户名是否已存在
        if (userService.existsByUsername(userRegisterRequest.getUsername())) {
            bindingResult.rejectValue("username", "error.user", "该用户名已被使用");
        }
        
        // 如果有错误，返回注册页面
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.user", bindingResult);
            redirectAttributes.addFlashAttribute("user", userRegisterRequest);
            return "redirect:/register";
        }

        // 注册用户
        userService.registerUser(userRegisterRequest);

        // 注册成功，重定向到登录页面
        redirectAttributes.addFlashAttribute("registrationSuccess", true);
        return "redirect:/login";
    }

    /**
     * API接口：用户登录
     * 
     * @param loginRequest 登录请求
     * @param authenticationManager 认证管理器
     * @return 登录结果
     */
    @PostMapping("/api/auth/login")
    @ResponseBody
    public ResponseEntity<?> authenticateUser(@RequestBody @Valid UserLoginRequest loginRequest,
                                            @Autowired AuthenticationManager authenticationManager) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        User user = (User) authentication.getPrincipal();
        
        return ResponseEntity.ok(new ApiResponse<>(true, "登录成功", user));
    }
    
    /**
     * API接口：用户注册
     * 
     * @param registerRequest 注册请求
     * @return 注册结果
     */
    @PostMapping("/api/auth/register")
    @ResponseBody
    public ResponseEntity<?> registerUser(@RequestBody @Valid UserRegisterRequest registerRequest) {
        if (userService.existsByUsername(registerRequest.getUsername())) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, "用户名已被使用", null));
        }
        
        User user = userService.registerUser(registerRequest);
        
        return ResponseEntity.ok(new ApiResponse<>(true, "用户注册成功", user));
    }
} 
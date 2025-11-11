package com.chonwuguanli.service.impl;

import com.chonwuguanli.dto.ProfileDTO;
import com.chonwuguanli.dto.UserLoginRequest;
import com.chonwuguanli.dto.UserRegisterRequest;
import com.chonwuguanli.model.User;
import com.chonwuguanli.repository.UserRepository;
import com.chonwuguanli.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 用户服务实现类
 * 实现用户相关的业务逻辑操作
 */
@Service
public class UserServiceImpl implements UserService, UserDetailsService {
    
    /**
     * 用户数据访问接口
     */
    private final UserRepository userRepository;
    
    /**
     * 密码编码器
     */
    private final PasswordEncoder passwordEncoder;
    
    @Value("${spring.servlet.multipart.location:uploads}")
    private String uploadDir;
    
    /**
     * 构造函数，通过依赖注入方式获取所需的组件
     * 
     * @param userRepository 用户数据访问接口
     * @param passwordEncoder 密码编码器
     */
    @Autowired
    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));
    }
    
    @Override
    public User findById(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("用户不存在，ID: " + id));
    }
    
    /**
     * 实现UserDetailsService接口的方法，用于Spring Security认证
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return findByUsername(username);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public User authenticate(UserLoginRequest loginRequest) {
        // 根据用户名查询用户
        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new BadCredentialsException("用户名或密码错误"));
        
        // 验证密码是否正确
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("用户名或密码错误");
        }
        
        return user;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public User register(String username, String password, String role) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("用户名已存在");
        }
        
        // 创建新用户对象
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password)); // 加密密码
        user.setRole(role);
        user.setCreateTime(LocalDateTime.now());
        
        // 保存用户并返回
        return userRepository.save(user);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public User registerUser(UserRegisterRequest registerRequest) {
        return register(
            registerRequest.getUsername(),
            registerRequest.getPassword(),
            "ROLE_USER" // 默认为普通用户角色
        );
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    
    @Override
    public User updateProfile(String username, ProfileDTO profileDTO) {
        User user = findByUsername(username);
        
        // 更新用户信息
        user.setRealName(profileDTO.getRealName());
        user.setEmail(profileDTO.getEmail());
        user.setPhone(profileDTO.getPhone());
        user.setBio(profileDTO.getBio());
        
        // 保存并返回更新后的用户
        return userRepository.save(user);
    }
    
    @Override
    public User uploadAvatar(String username, MultipartFile avatarFile) throws IOException {
        User user = findByUsername(username);
        
        // 确保上传目录存在
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        // 生成唯一的文件名
        String fileExtension = getFileExtension(avatarFile.getOriginalFilename());
        String fileName = UUID.randomUUID().toString() + fileExtension;
        Path filePath = uploadPath.resolve(fileName);
        
        // 保存文件
        Files.copy(avatarFile.getInputStream(), filePath);
        
        // 更新用户头像路径
        user.setAvatarUrl("/uploads/" + fileName);
        
        // 保存并返回更新后的用户
        return userRepository.save(user);
    }
    
    @Override
    public User changePassword(String username, String oldPassword, String newPassword) {
        User user = findByUsername(username);
        
        // 验证旧密码是否正确
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BadCredentialsException("原密码不正确");
        }
        
        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        
        // 保存并返回更新后的用户
        return userRepository.save(user);
    }
    
    // 获取文件扩展名
    private String getFileExtension(String filename) {
        if (filename == null) {
            return ".jpg"; // 默认扩展名
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex < 0) {
            return ".jpg"; // 如果没有扩展名，返回默认扩展名
        }
        return filename.substring(lastDotIndex);
    }
} 
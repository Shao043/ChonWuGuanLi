package com.chonwuguanli.service;

import com.chonwuguanli.dto.ProfileDTO;
import com.chonwuguanli.dto.UserLoginRequest;
import com.chonwuguanli.dto.UserRegisterRequest;
import com.chonwuguanli.model.User;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 用户服务接口
 * 提供用户相关的业务逻辑操作
 */
public interface UserService {
    
    /**
     * 根据用户名查找用户
     * 
     * @param username 用户名
     * @return 匹配的用户对象
     * @throws org.springframework.security.core.userdetails.UsernameNotFoundException 如果用户不存在
     */
    User findByUsername(String username);
    
    /**
     * 根据用户ID查找用户
     * 
     * @param id 用户ID
     * @return 匹配的用户对象
     * @throws jakarta.persistence.EntityNotFoundException 如果用户不存在
     */
    User findById(Integer id);
    
    /**
     * 验证用户登录凭据
     * 
     * @param loginRequest 包含用户名和密码的登录请求
     * @return 验证成功的用户对象
     * @throws org.springframework.security.authentication.BadCredentialsException 如果凭据无效
     */
    User authenticate(UserLoginRequest loginRequest);
    
    /**
     * 注册新用户
     * 
     * @param username 用户名
     * @param password 密码
     * @param role 用户角色
     * @return 创建的用户对象
     * @throws IllegalArgumentException 如果用户名已存在
     */
    User register(String username, String password, String role);
    
    /**
     * 根据用户注册请求对象注册用户
     * 
     * @param registerRequest 用户注册请求
     * @return 创建的用户对象
     */
    User registerUser(UserRegisterRequest registerRequest);
    
    /**
     * 检查用户名是否已存在
     * 
     * @param username 用户名
     * @return true如果用户名已存在，否则false
     */
    boolean existsByUsername(String username);
    
    /**
     * 更新用户个人资料
     * 
     * @param username 用户名
     * @param profileDTO 个人资料数据
     * @return 更新后的用户对象
     */
    User updateProfile(String username, ProfileDTO profileDTO);
    
    /**
     * 上传用户头像
     * 
     * @param username 用户名
     * @param avatarFile 头像文件
     * @return 更新后的用户对象
     * @throws IOException 如果文件处理出错
     */
    User uploadAvatar(String username, MultipartFile avatarFile) throws IOException;
    
    /**
     * 修改密码
     * 
     * @param username 用户名
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 更新后的用户对象
     * @throws org.springframework.security.authentication.BadCredentialsException 如果旧密码不正确
     */
    User changePassword(String username, String oldPassword, String newPassword);
} 
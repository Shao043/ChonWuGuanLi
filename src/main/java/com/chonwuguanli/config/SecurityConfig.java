package com.chonwuguanli.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security配置类
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * 配置安全过滤器链
     * 
     * @param http HTTP安全配置对象
     * @return 配置好的安全过滤器链
     * @throws Exception 如果配置过程中发生错误
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 开启CSRF保护
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))  // API路径忽略CSRF保护
            
            // 配置URL访问权限
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()  // 允许所有人访问认证相关的API
                .requestMatchers("/login", "/register", "/webjars/**", "/css/**", "/js/**", "/images/**", "/uploads/**", "/img/**").permitAll()  // 允许访问登录页和静态资源
                .requestMatchers("/profile/**").authenticated()  // 个人资料页需要认证
                .requestMatchers("/api/**").hasAnyRole("ADMIN", "USER")  // API访问需要ADMIN或USER角色
                .anyRequest().authenticated()  // 其他请求需要认证
            )
            
            // 配置表单登录
            .formLogin(form -> form
                .loginPage("/login")  // 指定登录页面
                .loginProcessingUrl("/perform_login")  // 登录处理URL
                .defaultSuccessUrl("/dashboard", true)  // 登录成功后的默认跳转页面
                .failureUrl("/login?error=true")  // 登录失败URL
                .permitAll()
            )
            
            // 配置注销
            .logout(logout -> logout
                .logoutUrl("/logout")  // 注销URL
                .logoutSuccessUrl("/login?logout=true")  // 注销成功后的URL
                .invalidateHttpSession(true)  // 使HTTP会话失效
                .deleteCookies("JSESSIONID")  // 删除JSESSIONID cookie
                .permitAll()
            );
        
        return http.build();
    }

    /**
     * 配置密码编码器
     * 
     * @return BCrypt密码编码器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    /**
     * 配置DaoAuthenticationProvider
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }
    
    /**
     * 配置认证管理器
     * 
     * @param authenticationConfiguration 认证配置
     * @return 认证管理器
     * @throws Exception 如果配置过程中发生错误
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
} 
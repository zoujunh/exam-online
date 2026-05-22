package com.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.common.BusinessException;
import com.exam.dto.LoginRequest;
import com.exam.dto.LoginResponse;
import com.exam.dto.RegisterRequest;
import com.exam.entity.User;
import com.exam.mapper.UserMapper;
import com.exam.security.CurrentUser;
import com.exam.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private static final String PHONE_PATTERN = "^1\\d{10}$";

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        if (request.getUsername() == null || request.getPassword() == null) {
            throw new BusinessException("请输入账号和密码");
        }
        if (!"admin".equals(request.getUsername()) && !request.getUsername().matches(PHONE_PATTERN)) {
            throw new BusinessException("学生登录账号必须是 11 位手机号");
        }
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (user == null || user.getEnabled() == null || user.getEnabled() != 1) {
            throw new BusinessException("账号不存在或已被禁用");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        CurrentUser currentUser = new CurrentUser(user.getId(), user.getUsername(), user.getRealName(), user.getRole());
        return new LoginResponse(jwtService.generate(currentUser), currentUser);
    }

    public void register(RegisterRequest request) {
        if (request.getUsername() == null || !request.getUsername().matches(PHONE_PATTERN)) {
            throw new BusinessException("注册账号必须是 11 位手机号");
        }
        if (request.getPassword() == null || request.getPassword().length() < 6) {
            throw new BusinessException("密码至少 6 位");
        }
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BusinessException("该手机号已经注册");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPhone(request.getPhone() == null || request.getPhone().isBlank() ? request.getUsername() : request.getPhone());
        if (!user.getPhone().matches(PHONE_PATTERN)) {
            throw new BusinessException("手机号必须是 11 位");
        }
        user.setEmail(request.getEmail());
        user.setRealName(request.getRealName() == null || request.getRealName().isBlank() ? request.getUsername() : request.getRealName());
        user.setRole("STUDENT");
        user.setEnabled(1);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userMapper.insert(user);
    }
}

package com.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.common.BusinessException;
import com.exam.dto.UserSaveRequest;
import com.exam.entity.User;
import com.exam.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private static final String PHONE_PATTERN = "^1\\d{10}$";
    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public List<User> students() {
        return userMapper.selectList(new LambdaQueryWrapper<User>()
                .eq(User::getRole, "STUDENT")
                .orderByDesc(User::getCreatedAt));
    }

    public void saveStudent(UserSaveRequest request) {
        User user = userMapper.selectById(request.getId());
        if (user == null || !"STUDENT".equals(user.getRole())) {
            throw new BusinessException("学生账号不存在");
        }
        if (request.getPhone() == null || !request.getPhone().matches(PHONE_PATTERN)) {
            throw new BusinessException("手机号必须是 11 位");
        }
        Long duplicate = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getPhone())
                .ne(User::getId, user.getId()));
        if (duplicate > 0) {
            throw new BusinessException("该手机号已被其他学生使用");
        }
        user.setUsername(request.getPhone());
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setEnabled(request.getEnabled() == null ? 1 : request.getEnabled());
        userMapper.updateById(user);
    }

    public void deleteStudent(Long id) {
        User user = userMapper.selectById(id);
        if (user == null || !"STUDENT".equals(user.getRole())) {
            throw new BusinessException("学生账号不存在");
        }
        userMapper.deleteById(id);
    }
}

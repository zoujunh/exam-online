package com.exam.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.entity.User;
import com.exam.mapper.UserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class DataInitializer implements CommandLineRunner {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final com.exam.mapper.QuestionCategoryMapper categoryMapper;

    public DataInitializer(UserMapper userMapper, PasswordEncoder passwordEncoder,
                           com.exam.mapper.QuestionCategoryMapper categoryMapper) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public void run(String... args) {
        seedAdmin();
        seedCategories();
    }

    private void seedCategories() {
        seedCategoryIfMissing("Java 基础", "Java 语言基础、集合、并发、JVM 等", 1);
        seedCategoryIfMissing("Vue 3 前端", "Vue 3 框架、组合式 API、响应式原理等", 2);
        seedCategoryIfMissing("MySQL 数据库", "SQL 语法、索引优化、事务隔离等", 3);
        seedCategoryIfMissing("C 语言", "C 语言基础、指针、内存管理、预处理等", 4);
        seedCategoryIfMissing("C++ 基础", "C++ 语法、面向对象、STL、RAII、多态等", 5);
    }

    private void seedCategoryIfMissing(String name, String desc, int sort) {
        Long count = categoryMapper.selectCount(new LambdaQueryWrapper<com.exam.entity.QuestionCategory>()
                .eq(com.exam.entity.QuestionCategory::getName, name));
        if (count > 0) return;
        com.exam.entity.QuestionCategory c = new com.exam.entity.QuestionCategory();
        c.setName(name); c.setDescription(desc); c.setSortNo(sort);
        categoryMapper.insert(c);
    }

    private void seedAdmin() {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, "admin"));
        if (count > 0) {
            return;
        }
        User user = new User();
        user.setUsername("admin");
        user.setRealName("系统管理员");
        user.setPhone("13800000000");
        user.setEmail("admin@example.com");
        user.setRole("ADMIN");
        user.setEnabled(1);
        user.setPassword(passwordEncoder.encode("123456"));
        userMapper.insert(user);
    }
}

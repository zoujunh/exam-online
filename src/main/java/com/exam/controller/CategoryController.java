package com.exam.controller;

import com.exam.common.ApiResponse;
import com.exam.entity.QuestionCategory;
import com.exam.service.QuestionCategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
public class CategoryController {
    private final QuestionCategoryService categoryService;

    public CategoryController(QuestionCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ApiResponse<List<QuestionCategory>> list() {
        return ApiResponse.ok(categoryService.list());
    }

    @PostMapping
    public ApiResponse<Long> save(@RequestBody QuestionCategory category) {
        return ApiResponse.ok(categoryService.save(category));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ApiResponse.ok();
    }
}
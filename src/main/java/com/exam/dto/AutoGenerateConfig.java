package com.exam.dto;

import lombok.Data;

import java.util.List;

@Data
public class AutoGenerateConfig {
    private String mode = "MANUAL";
    private List<CategoryQuestionCount> categoryQuestions;

    @Data
    public static class CategoryQuestionCount {
        private Long categoryId;
        private String categoryName;
        private Integer singleCount;
        private Integer subjectiveCount;
    }
}
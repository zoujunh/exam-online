package com.exam.dto;

import lombok.Data;

import java.util.List;

@Data
public class QuestionSaveRequest {
    private Long id;
    private String type;
    private String category;
    private String content;
    private List<String> options;
    private String answer;
    private Integer score;
    private String analysis;
}

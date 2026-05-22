package com.exam.dto;

import lombok.Data;

import java.util.List;

@Data
public class QuestionView {
    private Long id;
    private String type;
    private String content;
    private List<String> options;
    private Integer score;
}

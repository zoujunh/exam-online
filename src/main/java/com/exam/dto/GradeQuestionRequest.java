package com.exam.dto;

import lombok.Data;

@Data
public class GradeQuestionRequest {
    private Long questionId;
    private Integer score;
    private String comment;
}

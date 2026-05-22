package com.exam.dto;

import lombok.Data;

@Data
public class QuestionReviewResult {
    private Integer earnedScore;
    private Boolean correct;
    private Boolean reviewed;
    private String comment;
}

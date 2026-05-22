package com.exam.dto;

import lombok.Data;

import java.util.List;

@Data
public class QuestionReviewView {
    private Long id;
    private String type;
    private String content;
    private List<String> options;
    private String userAnswer;
    private String correctAnswer;
    private Integer score;
    private Integer earnedScore;
    private Boolean correct;
    private Boolean pendingReview;
    private String analysis;
    private String comment;
}

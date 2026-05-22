package com.exam.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ExamSaveRequest {
    private Long id;
    private String title;
    private String description;
    private Integer durationMinutes;
    private Integer passScore;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private String mode = "MANUAL";
    private List<Long> questionIds;
    private List<AutoGenerateConfig.CategoryQuestionCount> categoryQuestions;
}

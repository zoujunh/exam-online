package com.exam.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SubmitExamResponse {
    private Long recordId;
    private Integer score;
    private Integer totalScore;
}

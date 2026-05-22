package com.exam.dto;

import lombok.Data;

import java.util.List;

@Data
public class GradeRecordRequest {
    private Long recordId;
    private List<GradeQuestionRequest> grades;
}

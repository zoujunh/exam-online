package com.exam.dto;

import lombok.Data;

import java.util.Map;

@Data
public class SubmitExamRequest {
    private Long recordId;
    private Map<Long, String> answers;
}

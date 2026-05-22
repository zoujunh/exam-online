package com.exam.dto;

import lombok.Data;

import java.util.List;

@Data
public class QuestionImportRequest {
    private List<QuestionSaveRequest> questions;
}

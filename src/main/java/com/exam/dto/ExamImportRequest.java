package com.exam.dto;

import lombok.Data;

import java.util.List;

@Data
public class ExamImportRequest {
    private List<ExamImportItem> exams;
}

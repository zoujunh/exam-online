package com.exam.dto;

import com.exam.entity.Exam;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ExamPaperView {
    private Exam exam;
    private Long recordId;
    private LocalDateTime deadline;
    private List<QuestionView> questions;
}

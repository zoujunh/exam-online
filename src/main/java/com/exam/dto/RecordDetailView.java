package com.exam.dto;

import com.exam.entity.Exam;
import com.exam.entity.ExamRecord;
import lombok.Data;

import java.util.List;

@Data
public class RecordDetailView {
    private Exam exam;
    private ExamRecord record;
    private List<QuestionReviewView> questions;
    private Integer objectiveScore;
    private Integer subjectiveScore;
    private Boolean failed;
}

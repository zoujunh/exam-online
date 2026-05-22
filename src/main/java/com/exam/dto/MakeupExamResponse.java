package com.exam.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MakeupExamResponse {
    private Long makeupExamId;
    private int notifiedStudents;
}

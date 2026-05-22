package com.exam.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminRecordView {
    private Long id;
    private Long examId;
    private String examTitle;
    private Long userId;
    private String studentName;
    private String username;
    private LocalDateTime submitTime;
    private Integer score;
    private Integer totalScore;
    private Integer passScore;
    private Integer failFlag;
    private String status;
}

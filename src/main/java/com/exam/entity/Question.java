package com.exam.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("question")
public class Question {
    private Long id;
    private String type;
    private String category;
    private String content;
    private String optionsJson;
    private String answer;
    private Integer score;
    private String analysis;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

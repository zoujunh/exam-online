package com.exam.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("question_category")
public class QuestionCategory {
    private Long id;
    private String name;
    private String description;
    private Integer sortNo;
    private LocalDateTime createdAt;
}
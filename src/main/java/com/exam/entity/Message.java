package com.exam.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("site_message")
public class Message {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private Integer readFlag;
    private LocalDateTime createdAt;
}

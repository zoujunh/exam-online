package com.exam.dto;

import lombok.Data;

@Data
public class UserSaveRequest {
    private Long id;
    private String username;
    private String realName;
    private String phone;
    private String email;
    private Integer enabled;
}

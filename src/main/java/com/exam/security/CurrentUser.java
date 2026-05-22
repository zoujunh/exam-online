package com.exam.security;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CurrentUser {
    private Long id;
    private String username;
    private String realName;
    private String role;
}

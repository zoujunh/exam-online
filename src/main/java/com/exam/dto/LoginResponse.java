package com.exam.dto;

import com.exam.security.CurrentUser;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private CurrentUser user;
}

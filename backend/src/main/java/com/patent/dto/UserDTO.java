package com.patent.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private String realName;
    private String email;
    private String phone;
    private String role;
    private Boolean enabled;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

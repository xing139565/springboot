package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;

public class UserCreateDTO {
    @NotBlank(message = "用户名不能为空")
    private String username;

    private String email;

    public UserCreateDTO() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}

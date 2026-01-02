package com.pleps.plepsbackend.dto.request;

/**
 * 用户资料更新请求DTO
 */
public class ProfileUpdateDTO {

    private String username;
    private String email;

    public ProfileUpdateDTO() {}

    // Getter/Setter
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

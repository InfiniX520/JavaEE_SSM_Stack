package com.pleps.plepsbackend.dto.response;

/**
 * 用户信息响应VO
 */
public class UserVO {

    private Long id;
    private String username;
    private String email;
    private String avatar;

    public UserVO() {}

    public UserVO(Long id, String username, String email, String avatar) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.avatar = avatar;
    }

    // Getter/Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
}

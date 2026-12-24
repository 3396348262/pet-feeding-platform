package com.lisenhang.petfeeding.dto;

/** 登录成功后返回给前端的信息，前端存 token 并放进请求头 X-Token。 */
public class LoginVO {

    private final String token;
    private final Long userId;
    private final String username;
    private final String realName;
    private final String role;

    public LoginVO(String token, Long userId, String username, String realName, String role) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.realName = realName;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getRealName() {
        return realName;
    }

    public String getRole() {
        return role;
    }
}

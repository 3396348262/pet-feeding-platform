package com.lisenhang.petfeeding.controller;

import com.lisenhang.petfeeding.common.Result;
import com.lisenhang.petfeeding.config.UserContext;
import com.lisenhang.petfeeding.dto.LoginRequest;
import com.lisenhang.petfeeding.dto.LoginVO;
import com.lisenhang.petfeeding.entity.User;
import com.lisenhang.petfeeding.service.AuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;

/** 登录、退出、当前用户。 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginRequest request) {
        return Result.ok("登录成功", authService.login(request.getUsername().trim(), request.getPassword()));
    }

    @PostMapping("/logout")
    public Result<Boolean> logout(@RequestHeader(value = "X-Token", required = false) String token) {
        authService.logout(token);
        return Result.ok("已退出登录", true);
    }

    @GetMapping("/me")
    public Result<Map<String, Object>> me() {
        User user = UserContext.get();
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("userId", user.getId());
        map.put("username", user.getUsername());
        map.put("realName", user.getRealName());
        map.put("role", user.getRole());
        return Result.ok(map);
    }
}

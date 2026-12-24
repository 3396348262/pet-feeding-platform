package com.lisenhang.petfeeding.service;

import com.lisenhang.petfeeding.common.BusinessException;
import com.lisenhang.petfeeding.dto.LoginVO;
import com.lisenhang.petfeeding.entity.User;
import com.lisenhang.petfeeding.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录与令牌管理。
 * 令牌保存在服务端内存（重启即失效，需要重新登录），足以满足单机部署的课程项目；
 * 若要横向扩展可换成 Redis 或 JWT，接口不变。
 */
@Service
public class AuthService {

    private final UserMapper userMapper;

    /** token -> 用户 */
    private final Map<String, User> sessions = new ConcurrentHashMap<>();

    public AuthService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public LoginVO login(String username, String rawPassword) {
        User user = userMapper.selectByUsername(username);
        // 账号不存在与密码错误给同一句提示，避免暴露账号是否存在
        if (user == null || !sha256(rawPassword).equalsIgnoreCase(user.getPassword())) {
            throw new BusinessException(400, "账号或密码不正确");
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        sessions.put(token, user);
        return new LoginVO(token, user.getId(), user.getUsername(), user.getRealName(), user.getRole());
    }

    public void logout(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }

    public User userByToken(String token) {
        return token == null ? null : sessions.get(token);
    }

    public static String sha256(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("密码摘要计算失败", e);
        }
    }
}

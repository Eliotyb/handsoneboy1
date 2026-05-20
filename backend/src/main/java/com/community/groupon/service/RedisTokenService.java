package com.community.groupon.service;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class RedisTokenService {
    
    private static final Map<String, TokenInfo> tokenDatabase = new HashMap<>();

    public void saveToken(String token, Long userId, String username, Integer role) {
        TokenInfo info = new TokenInfo(userId, username, role);
        tokenDatabase.put(token, info);
        System.out.println("[Token] 已保存: " + token);
    }

    public void deleteToken(String token) {
        tokenDatabase.remove(token);
        System.out.println("[Token] 已删除: " + token);
    }

    public TokenInfo getTokenInfo(String token) {
        return tokenDatabase.get(token);
    }

    public static class TokenInfo {
        private Long userId;
        private String username;
        private Integer role;

        public TokenInfo(Long userId, String username, Integer role) {
            this.userId = userId;
            this.username = username;
            this.role = role;
        }

        public Long getUserId() { return userId; }
        public String getUsername() { return username; }
        public Integer getRole() { return role; }
    }
}

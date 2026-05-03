package com.hnkj.campuspracticesystem.util;

import org.springframework.stereotype.Component;

@Component
public class JwtUtil {
    // 后续会填充具体逻辑
    public boolean validateToken(String token) {
        return true; // 暂时永远返回 true，方便测试启动
    }

    public String getUsernameFromToken(String token) {
        return "testUser"; // 暂时返回固定值
    }
}
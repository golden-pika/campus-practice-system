package com.hnkj.campuspracticesystem.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    private String secret;
    private Long expiration;
    private String header;
    private String prefix;

    // 👇 手动添加 Getter 方法（替代 @Data）
    public String getSecret() { return secret; }
    public void setSecret(String secret) { this.secret = secret; }

    public Long getExpiration() { return expiration; }
    public void setExpiration(Long expiration) { this.expiration = expiration; }

    public String getHeader() { return header; }
    public void setHeader(String header) { this.header = header; }

    public String getPrefix() { return prefix; }
    public void setPrefix(String prefix) { this.prefix = prefix; }
}
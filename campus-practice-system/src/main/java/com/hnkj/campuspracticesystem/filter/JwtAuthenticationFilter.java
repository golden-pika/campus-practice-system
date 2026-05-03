package com.hnkj.campuspracticesystem.filter;

import com.hnkj.campuspracticesystem.service.UserDetailsServiceImpl;
import com.hnkj.campuspracticesystem.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. 获取请求头中的 Token
        String header = request.getHeader("Authorization");

        // 2. 判断 Header 是否为空 或 不以 "Bearer " 开头
        if (!StringUtils.hasText(header) || !header.startsWith("Bearer ")) {
            // 没有 Token，直接放行（让 Spring Security 去处理 401，或者如果是白名单则直接通过）
            filterChain.doFilter(request, response);
            return;
        }

        // 3. 提取 Token (去掉 "Bearer " 前缀)
        String token = header.substring(7);

        try {
            // 4. 【修复点】从 Token 中解析用户名
            // 注意：这里假设你的 JwtUtil 有 getUsernameFromToken(String token) 方法
            String username = jwtUtil.getUsernameFromToken(token);

            // 5. 如果用户名有效 且 当前上下文没有认证信息
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // 6. 加载用户详情
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // 7. 【修复点】验证 Token 是否有效
                // 你的 validateToken 方法只接受 1 个参数 (token)，所以这里只传 token
                // 如果验证失败，validateToken 应该返回 false
                if (jwtUtil.validateToken(token)) {

                    // 8. 构建 Authentication 对象
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // 9. 存入 SecurityContext
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (Exception e) {
            // 如果 Token 解析失败或验证失败，打印日志并继续（相当于未登录）
            System.out.println("Token 验证失败: " + e.getMessage());
            // 不要在这里直接返回 401，让 SecurityConfig 中的 exceptionEntryPoint 统一处理
        }

        // 10. 继续执行过滤器链
        filterChain.doFilter(request, response);
    }
}
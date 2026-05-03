package com.hnkj.campuspracticesystem.config;

import com.hnkj.campuspracticesystem.filter.JwtAuthenticationFilter;
import com.hnkj.campuspracticesystem.service.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// 👇 1. 新增导入：CORS 相关类
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) { return rawPassword.toString(); }
            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                return rawPassword.toString().equals(encodedPassword);
            }
        };
    }

    @Bean
    public AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return new ProviderManager(provider);
    }

    // 👇 2. 新增方法：定义 CORS 配置源
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // 允许所有来源 (开发环境)
        configuration.setAllowedOriginPatterns(List.of("*"));
        // 如果生产环境，请改为: configuration.setAllowedOrigins(List.of("http://your-domain.com"));

        // 允许的方法
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));

        // 允许的头部
        configuration.setAllowedHeaders(List.of("*"));

        // 允许携带凭证 (Cookie/Token)
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 对所有路径应用此配置
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        System.out.println(">>> 🔥🔥🔥 SecurityConfig 重新加载！！！");

        http
                // 👇 3. 核心修改：启用 CORS (必须放在 csrf 之前！)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        // 放行登录接口
                        .requestMatchers("/user/**", "/api/user/**").permitAll()

                        // 放行其他业务接口 (你的 Apply.vue 请求的是 /student/application/apply)
                        // ⚠️ 注意：确保这里的路径匹配你的 Controller
                        .requestMatchers("/application/**", "/project/**").permitAll()
                        .requestMatchers("/api/application/**", "/api/project/**").permitAll()
                        .requestMatchers("/student/**", "/admin/**").permitAll() // 👈 补充 student 路径

                        // 放行文档
                        .requestMatchers(
                                "/swagger-ui.html", "/swagger-ui/**",
                                "/doc.html", "/v3/api-docs/**", "/webjars/**"
                        ).permitAll()

                        // 其他所有请求需要认证 (或者暂时全部 permitAll 方便调试)
                        .anyRequest().permitAll()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
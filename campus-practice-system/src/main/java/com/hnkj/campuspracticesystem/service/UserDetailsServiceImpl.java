package com.hnkj.campuspracticesystem.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hnkj.campuspracticesystem.entity.User;
import com.hnkj.campuspracticesystem.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. 查询数据库
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(queryWrapper);

        // --- [特殊处理] 如果是测试用户 "testUser" 但数据库里没有，手动创建一个 ---
        if (user == null) {
            if ("testUser".equals(username)) {
                // 创建一个内存中的测试用户，赋予 ADMIN 权限以便测试所有接口
                return new org.springframework.security.core.userdetails.User(
                        "testUser",
                        "password", // 密码占位符
                        true,       // 账户未过期
                        true,       // 凭证未过期
                        true,       // 账户未锁定
                        true,       // 账户未禁用
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"))
                );
            }
            // 如果既不是 testUser，数据库里也没找到，才真正报错
            throw new UsernameNotFoundException("用户不存在：" + username);
        }

        // 2. 转换权限
        // 【修改点】不再尝试获取 user.getRole()，直接给所有数据库用户默认赋予 ROLE_USER 权限
        // 如果你以后需要动态角色，可以在 User 实体里加上 role 字段，或者在这里根据 userId 查角色表
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));

        // 3. 返回 Spring Security 的 UserDetails 对象
        // 注意：确保 user.getPassword() 不为 null，如果数据库里是 null，可能会报错，这里做个保护
        String password = user.getPassword() != null ? user.getPassword() : "noop";

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                password,
                authorities
        );
    }
}
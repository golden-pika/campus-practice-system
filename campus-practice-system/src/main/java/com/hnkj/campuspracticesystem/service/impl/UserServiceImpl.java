package com.hnkj.campuspracticesystem.service.impl; // 检查包名

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hnkj.campuspracticesystem.entity.User;
import com.hnkj.campuspracticesystem.mapper.UserMapper;
import com.hnkj.campuspracticesystem.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public User login(String username, String password) {
        System.out.println(">>> 收到登录请求: user=" + username + ", pass=" + password);

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username)
                .eq(User::getPassword, password);

        User user = this.getOne(wrapper);

        if (user == null) {
            System.out.println(">>> ❌ 数据库查询结果为 NULL");
        } else {
            System.out.println(">>> ✅ 查询到用户对象: ID=" + user.getId() + ", Name=" + user.getUsername());
        }

        return user;
    }

    @Override
    public User getByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return this.getOne(wrapper);
    }
}
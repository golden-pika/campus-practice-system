package com.hnkj.campuspracticesystem.service; // 检查包名

import com.baomidou.mybatisplus.extension.service.IService;
import com.hnkj.campuspracticesystem.entity.User;

public interface UserService extends IService<User> {
    User login(String username, String password);
    User getByUsername(String username);
}
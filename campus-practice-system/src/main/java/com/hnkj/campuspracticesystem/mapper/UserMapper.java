package com.hnkj.campuspracticesystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hnkj.campuspracticesystem.entity.User;
import org.apache.ibatis.annotations.Mapper; // <--- 1. 导入这个

@Mapper // <--- 2. 必须有这个注解！
public interface UserMapper extends BaseMapper<User> {
}
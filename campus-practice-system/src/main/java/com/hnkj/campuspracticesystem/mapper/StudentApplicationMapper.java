package com.hnkj.campuspracticesystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hnkj.campuspracticesystem.entity.StudentApplication; // 👈 确认这里也是正确的包名
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StudentApplicationMapper extends BaseMapper<StudentApplication> {
}
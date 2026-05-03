package com.hnkj.campuspracticesystem.service;

import com.hnkj.campuspracticesystem.dto.ApplyDTO;
import com.hnkj.campuspracticesystem.entity.Application; // 👈 导入实体类

import java.util.List; // 👈 导入 List 接口

public interface ApplicationService {

    /**
     * 处理报名申请
     */
    void apply(ApplyDTO dto);

    /**
     * 根据学生ID获取其所有申请记录
     */
    List<Application> getMyApplications(Long studentId);
}
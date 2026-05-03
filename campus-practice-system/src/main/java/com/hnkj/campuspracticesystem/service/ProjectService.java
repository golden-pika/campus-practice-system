package com.hnkj.campuspracticesystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hnkj.campuspracticesystem.entity.Project;

public interface ProjectService extends IService<Project> {

    // 1. 分页查询（支持企业ID过滤）
    Page<Project> getProjectList(int current, int size, String keyword, String status, String enterpriseId);

    // 2. 发布项目 -> 返回 Long (项目ID)，而不是 boolean
    Long publishProject(Project project, Long userId);

    // 3. 关闭项目 -> 增加 userId 参数用于权限校验
    boolean closeProject(Long id, Long userId);

    // 4. 新增：学生报名
    Long applyForProject(Long projectId, Long studentId, String resumeUrl, String coverLetter);

    // 5. 新增：审核报名
    void auditApplication(Long applicationId, boolean isPass, String remark, Long auditorId);
}
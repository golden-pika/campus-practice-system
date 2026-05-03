package com.hnkj.campuspracticesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hnkj.campuspracticesystem.entity.Application;
import com.hnkj.campuspracticesystem.entity.Enterprise;
import com.hnkj.campuspracticesystem.entity.Project;
import com.hnkj.campuspracticesystem.mapper.ApplicationMapper;
import com.hnkj.campuspracticesystem.mapper.EnterpriseMapper;
import com.hnkj.campuspracticesystem.mapper.ProjectMapper;
import com.hnkj.campuspracticesystem.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {

    @Autowired
    private ApplicationMapper applicationMapper;

    private static final int STATUS_RECRUITING = 2;
    private static final int STATUS_CLOSED = 5;
    private static final int STATUS_COMPLETED = 4;

    @Override
    public Page<Project> getProjectList(int current, int size, String keyword, String status, String enterpriseId) {
        Page<Project> page = new Page<>(current, size);
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();

        // 企业ID过滤（企业用户只能看到自己的项目）
        if (StringUtils.hasText(enterpriseId)) {
            try {
                Long enterpriseIdVal = Long.parseLong(enterpriseId);
                wrapper.eq(Project::getEnterpriseId, enterpriseIdVal);
            } catch (NumberFormatException e) {
                // 忽略非法企业ID
            }
        }

        if (StringUtils.hasText(keyword)) {
            // 确保 Project 类里有 getTitle() 和 getTags()
            wrapper.and(w -> w.like(Project::getTitle, keyword)
                    .or().like(Project::getTags, keyword));
        }

        if (StringUtils.hasText(status)) {
            try {
                int statusVal = Integer.parseInt(status);
                wrapper.eq(Project::getStatus, statusVal);
            } catch (NumberFormatException e) {
                // 忽略非法状态
            }
        }

        wrapper.eq(Project::getIsDeleted, 0);
        wrapper.orderByDesc(Project::getCreateTime);

        return this.page(page, wrapper);
    }

    @Autowired
    private EnterpriseMapper enterpriseMapper;

    @Override
    public Long publishProject(Project project, Long userId) {
        project.setEnterpriseId(userId);
        
        // 获取企业名称并设置
        Enterprise enterprise = enterpriseMapper.selectById(userId);
        if (enterprise != null) {
            project.setEnterpriseName(enterprise.getName());
        } else {
            project.setEnterpriseName("未知企业");
        }
        
        project.setCurrentStudents(0);
        if (project.getStatus() == null) {
            project.setStatus(STATUS_RECRUITING);
        }
        if (project.getCreateTime() == null) {
            project.setCreateTime(LocalDateTime.now());
        }
        project.setIsDeleted(0);
        this.save(project);
        return project.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean closeProject(Long id, Long userId) {
        Project project = this.getById(id);
        if (project == null || project.getIsDeleted() == 1) {
            throw new RuntimeException("项目不存在");
        }
        if (!project.getEnterpriseId().equals(userId)) {
            throw new RuntimeException("无权操作该项目");
        }
        if (project.getStatus() == STATUS_COMPLETED || project.getStatus() == STATUS_CLOSED) {
            throw new RuntimeException("该项目已结束");
        }

        project.setStatus(STATUS_CLOSED);
        return this.updateById(project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyForProject(Long projectId, Long studentId, String resumeUrl, String coverLetter) {
        Project project = this.getById(projectId);
        if (project == null || project.getIsDeleted() == 1) {
            throw new RuntimeException("项目不存在");
        }
        if (project.getStatus() != STATUS_RECRUITING) {
            throw new RuntimeException("该项目不可报名");
        }

        LambdaQueryWrapper<Application> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Application::getProjectId, projectId)
                .eq(Application::getStudentId, studentId);
        if (applicationMapper.selectOne(queryWrapper) != null) {
            throw new RuntimeException("请勿重复报名");
        }

        Application application = new Application();
        application.setProjectId(projectId);
        application.setStudentId(studentId);
        application.setStatus(0);
        application.setResumeUrl(resumeUrl);
        application.setCoverLetter(coverLetter);
        application.setApplyTime(LocalDateTime.now());

        applicationMapper.insert(application);
        return application.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditApplication(Long applicationId, boolean isPass, String remark, Long auditorId) {
        Application app = applicationMapper.selectById(applicationId);
        if (app == null) throw new RuntimeException("报名记录不存在");
        if (app.getStatus() != 0) throw new RuntimeException("该报名已处理");

        Project project = this.getById(app.getProjectId());
        if (project == null || !project.getEnterpriseId().equals(auditorId)) {
            throw new RuntimeException("无权审核");
        }

        if (isPass) {
            int rows = this.baseMapper.updateStudentCount(app.getProjectId());
            if (rows == 0) {
                throw new RuntimeException("名额已满，审核失败");
            }
            app.setStatus(1); // 录用

            // 检查是否满员自动关闭招募
            if (project.getCurrentStudents() + 1 >= project.getMaxStudents()) {
                Project pUpdate = new Project();
                pUpdate.setId(project.getId());
                pUpdate.setStatus(3); // 进行中
                this.updateById(pUpdate);
            }
        } else {
            app.setStatus(2); // 拒绝
        }

        app.setAuditRemark(remark);
        app.setAuditTime(LocalDateTime.now());
        applicationMapper.updateById(app);
    }
}
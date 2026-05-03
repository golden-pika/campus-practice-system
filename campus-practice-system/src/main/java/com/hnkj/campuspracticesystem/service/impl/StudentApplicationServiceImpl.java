package com.hnkj.campuspracticesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hnkj.campuspracticesystem.common.ResultVO;
import com.hnkj.campuspracticesystem.entity.Application;
import com.hnkj.campuspracticesystem.entity.Project;
import com.hnkj.campuspracticesystem.entity.Submission;
import com.hnkj.campuspracticesystem.exception.BusinessException;
import com.hnkj.campuspracticesystem.mapper.ApplicationMapper;
import com.hnkj.campuspracticesystem.mapper.ProjectMapper;
import com.hnkj.campuspracticesystem.mapper.SubmissionMapper;
import com.hnkj.campuspracticesystem.service.StudentApplicationService;
import com.hnkj.campuspracticesystem.vo.ApplicationVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentApplicationServiceImpl extends ServiceImpl<ApplicationMapper, Application> implements StudentApplicationService {

    @Autowired
    private ApplicationMapper applicationMapper;

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private SubmissionMapper submissionMapper;

    // ================= 状态常量定义 (请根据数据库实际值调整) =================
    // 申请状态
    private static final int STATUS_AUDIT_PENDING = 0; // 待审核
    private static final int STATUS_PASS = 1;          // 已通过
    private static final int STATUS_REJECT = 2;        // 已拒绝
    private static final int STATUS_CANCEL = 3;        // 已取消

    // 项目状态 (重点修改这里)
    private static final int PROJECT_STATUS_DRAFT = 0;       // 草稿
    private static final int PROJECT_STATUS_AUDIT = 1;       // 审核中
    private static final int PROJECT_STATUS_RECRUITING = 2;  // 👈 招募中 (通常为此值，若数据库为1请改回1)
    private static final int PROJECT_STATUS_FULL = 3;        // 已满/已结束

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<String> apply(Long projectId, Long studentId, String resumeUrl, String coverLetter) {
        if (projectId == null || studentId == null) {
            return ResultVO.error("项目ID和学生ID不能为空");
        }

        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            return ResultVO.error("项目不存在");
        }

        // 检查项目状态是否为"招募中"
        if (!Integer.valueOf(PROJECT_STATUS_RECRUITING).equals(project.getStatus())) {
            // 👇 返回具体状态码，方便调试
            return ResultVO.error("该项目当前不可报名 (当前状态码: " + project.getStatus() + ", 期望状态码: " + PROJECT_STATUS_RECRUITING + ")");
        }

        // 检查人数是否已满
        if (project.getCurrentStudents() >= project.getMaxStudents()) {
            return ResultVO.error("名额已满");
        }

        // 检查是否重复报名（待审核或已通过状态）
        LambdaQueryWrapper<Application> activeQueryWrapper = new LambdaQueryWrapper<>();
        activeQueryWrapper.eq(Application::getProjectId, projectId)
                .eq(Application::getStudentId, studentId)
                .in(Application::getStatus, STATUS_AUDIT_PENDING, STATUS_PASS);

        if (applicationMapper.selectOne(activeQueryWrapper) != null) {
            return ResultVO.error("您已报名该项目");
        }

        // 检查是否有被拒绝的记录，如果有则更新
        LambdaQueryWrapper<Application> rejectedQueryWrapper = new LambdaQueryWrapper<>();
        rejectedQueryWrapper.eq(Application::getProjectId, projectId)
                .eq(Application::getStudentId, studentId)
                .eq(Application::getStatus, STATUS_REJECT);

        Application rejectedApp = applicationMapper.selectOne(rejectedQueryWrapper);
        
        Application newApp;
        if (rejectedApp != null) {
            // 更新被拒绝的记录
            newApp = rejectedApp;
            newApp.setResumeUrl(resumeUrl);
            newApp.setCoverLetter(coverLetter);
            newApp.setApplyTime(LocalDateTime.now());
        } else {
            // 创建新的报名记录
            newApp = new Application();
            newApp.setProjectId(projectId);
            newApp.setStudentId(studentId);
            newApp.setResumeUrl(resumeUrl);
            newApp.setCoverLetter(coverLetter);
        }
        
        // 根据项目的审核设置决定报名状态
        // 检查项目描述中是否包含无需审核的标记
        boolean needAudit = true;
        System.out.println("项目ID: " + projectId);
        System.out.println("项目标题: " + project.getTitle());
        System.out.println("项目描述: " + project.getDescription());
        if (project.getDescription() != null) {
            System.out.println("描述包含[无需审核]: " + project.getDescription().contains("[无需审核]"));
            if (project.getDescription().contains("[无需审核]")) {
                needAudit = false;
            }
        }
        
        if (!needAudit) {
            // 无需审核，直接通过
            newApp.setStatus(STATUS_PASS);
            newApp.setAuditTime(LocalDateTime.now());
        } else {
            // 需要审核，设为待审核状态
            newApp.setStatus(STATUS_AUDIT_PENDING);
        }
        
        newApp.setApplyTime(LocalDateTime.now());

        if (rejectedApp != null) {
            // 更新被拒绝的记录
            if (applicationMapper.updateById(newApp) <= 0) {
                throw new BusinessException("更新报名记录失败");
            }
        } else {
            // 创建新的报名记录
            if (applicationMapper.insert(newApp) <= 0) {
                throw new BusinessException("创建报名记录失败");
            }
        }

        // 乐观锁更新项目人数 (current_students + 1, version + 1)
        UpdateWrapper<Project> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", projectId)
                .eq("version", project.getVersion())
                .apply("current_students < max_students"); // 双重检查防止超卖
        updateWrapper.setSql("current_students = current_students + 1");
        updateWrapper.setSql("version = version + 1");

        if (projectMapper.update(null, updateWrapper) == 0) {
            // 如果更新失败，回滚插入的报名记录逻辑可由事务自动处理，或者抛出异常
            throw new BusinessException("并发冲突或名额已满，请重试");
        }

        return ResultVO.success("报名成功");
    }

    @Override
    public List<ApplicationVO> getMyApplications(Long studentId) {
        if (studentId == null) {
            throw new BusinessException("学生ID不能为空");
        }

        LambdaQueryWrapper<Application> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Application::getStudentId, studentId)
                .orderByDesc(Application::getApplyTime);

        List<Application> list = applicationMapper.selectList(queryWrapper);
        return buildVOList(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelApplication(Long appId, Long studentId) {
        if (appId == null || studentId == null) {
            throw new BusinessException("参数错误");
        }

        Application app = applicationMapper.selectById(appId);
        if (app == null || !app.getStudentId().equals(studentId)) {
            throw new BusinessException("无权操作该申请");
        }
        if (!Integer.valueOf(STATUS_AUDIT_PENDING).equals(app.getStatus())) {
            throw new BusinessException("只有待审核状态可取消");
        }

        app.setStatus(STATUS_CANCEL);
        applicationMapper.updateById(app);

        // 释放名额
        releaseQuota(app.getProjectId());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditApplication(Long appId, Integer pass, String reason) {
        if (appId == null || pass == null) {
            throw new BusinessException("参数错误");
        }

        Application app = applicationMapper.selectById(appId);
        if (app == null) {
            throw new BusinessException("申请不存在");
        }
        if (!Integer.valueOf(STATUS_AUDIT_PENDING).equals(app.getStatus())) {
            throw new BusinessException("该申请已处理");
        }

        if (pass == 1) {
            // 通过
            app.setStatus(STATUS_PASS);
            app.setAuditRemark(reason);
            // 通过不需要释放名额，因为报名时已经占用了
        } else {
            // 拒绝
            app.setStatus(STATUS_REJECT);
            app.setRejectReason(reason);
            // 拒绝需要释放名额
            releaseQuota(app.getProjectId());
        }

        app.setAuditTime(LocalDateTime.now());
        applicationMapper.updateById(app);

        // 检查项目是否已满，若满则自动关闭招募
        checkAndUpdateProjectStatus(app.getProjectId());
    }

    @Override
    public List<ApplicationVO> exportApprovedList(Long projectId) {
        if (projectId == null) {
            throw new BusinessException("项目ID不能为空");
        }

        LambdaQueryWrapper<Application> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Application::getProjectId, projectId)
                .eq(Application::getStatus, STATUS_PASS)
                .orderByDesc(Application::getAuditTime);

        List<Application> list = applicationMapper.selectList(queryWrapper);
        return buildVOList(list);
    }
    
    @Override
    public List<ApplicationVO> getAllByProjectId(Long projectId) {
        if (projectId == null) {
            throw new BusinessException("项目ID不能为空");
        }

        LambdaQueryWrapper<Application> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Application::getProjectId, projectId)
                .orderByDesc(Application::getApplyTime);

        List<Application> list = applicationMapper.selectList(queryWrapper);
        return buildVOList(list);
    }

    // ================= 私有辅助方法 =================

    /**
     * 释放项目名额 (current_students - 1)
     */
    private void releaseQuota(Long projectId) {
        Project project = projectMapper.selectById(projectId);
        if (project == null) return;

        UpdateWrapper<Project> uw = new UpdateWrapper<>();
        uw.eq("id", projectId)
                .eq("version", project.getVersion())
                .apply("current_students > 0");
        uw.setSql("current_students = current_students - 1");
        uw.setSql("version = version + 1");

        if (projectMapper.update(null, uw) == 0) {
            // 如果更新失败，可能是版本号不一致，抛出异常由事务回滚
            throw new BusinessException("释放名额失败 (并发冲突)");
        }
    }

    /**
     * 检查并更新项目状态 (如果人数满了，自动设为已满状态)
     */
    private void checkAndUpdateProjectStatus(Long projectId) {
        Project project = projectMapper.selectById(projectId);
        if (project == null) return;

        // 如果当前是招募中，且人数 >= 最大人数，则更新状态为"已满"
        if (project.getCurrentStudents() >= project.getMaxStudents()
                && Integer.valueOf(PROJECT_STATUS_RECRUITING).equals(project.getStatus())) {

            UpdateWrapper<Project> uw = new UpdateWrapper<>();
            uw.eq("id", projectId).set("status", PROJECT_STATUS_FULL);
            projectMapper.update(null, uw);
        }
    }

    @Override
    public Application getApplicationById(Long applicationId) {
        return applicationMapper.selectById(applicationId);
    }

    @Override
    public boolean uploadProject(Long applicationId, Long projectId, Long studentId, String description, String projectUrl, String fileUrl) {
        try {
            // 创建提交记录
            Submission submission = new Submission();
            submission.setMilestoneId(0L); // 设置默认值
            submission.setProjectId(projectId);
            submission.setStudentId(studentId);
            submission.setContentText(description);
            submission.setFileUrls(fileUrl);
            submission.setAuditStatus(0); // 0-待验收
            submission.setSubmitTime(LocalDateTime.now());
            submission.setVersion(1);

            // 保存提交记录
            return submissionMapper.insert(submission) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException("上传项目失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteApplication(Long appId, Long studentId) {
        if (appId == null || studentId == null) {
            throw new BusinessException("参数错误");
        }
        
        Application app = applicationMapper.selectById(appId);
        if (app == null || !app.getStudentId().equals(studentId)) {
            throw new BusinessException("无权操作该申请");
        }
        
        // 删除相关的提交记录
        LambdaQueryWrapper<Submission> submissionWrapper = new LambdaQueryWrapper<>();
        submissionWrapper.eq(Submission::getProjectId, app.getProjectId())
                .eq(Submission::getStudentId, studentId);
        submissionMapper.delete(submissionWrapper);
        
        // 删除申请记录
        applicationMapper.deleteById(appId);
        
        // 如果是待审核状态，释放名额
        if (Integer.valueOf(STATUS_AUDIT_PENDING).equals(app.getStatus())) {
            releaseQuota(app.getProjectId());
        }
        
        return true;
    }

    /**
     * 构建 VO 列表
     */
    private List<ApplicationVO> buildVOList(List<Application> applications) {
        return applications.stream().map(app -> {
            ApplicationVO vo = new ApplicationVO();
            BeanUtils.copyProperties(app, vo);
            vo.setStatusDesc(getStatusDesc(app.getStatus()));

            Project project = projectMapper.selectById(app.getProjectId());
            if (project != null) {
                vo.setProjectName(project.getTitle());
                vo.setEnterpriseId(project.getEnterpriseId());
                vo.setEnterpriseName(project.getEnterpriseName());
                vo.setDescription(project.getDescription());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 获取状态描述
     */
    private String getStatusDesc(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待审核";
            case 1: return "已通过";
            case 2: return "已拒绝";
            case 3: return "已取消";
            default: return "未知 (" + status + ")";
        }
    }
}
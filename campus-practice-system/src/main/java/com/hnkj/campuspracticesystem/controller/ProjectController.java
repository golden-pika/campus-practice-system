package com.hnkj.campuspracticesystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hnkj.campuspracticesystem.entity.Project;
import com.hnkj.campuspracticesystem.entity.ProjectProgress;
import com.hnkj.campuspracticesystem.entity.Student;
import com.hnkj.campuspracticesystem.entity.Submission;
import com.hnkj.campuspracticesystem.mapper.ProjectProgressMapper;
import com.hnkj.campuspracticesystem.mapper.StudentMapper;
import com.hnkj.campuspracticesystem.mapper.SubmissionMapper;
import com.hnkj.campuspracticesystem.service.ProjectService;
import com.hnkj.campuspracticesystem.service.StudentApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "项目管理模块", description = "包含项目的发布、查询、审核等操作")
@RestController
@RequestMapping("/project")
public class ProjectController {

    @Autowired
    private ProjectService projectService;
    
    @Autowired
    private StudentApplicationService applicationService;
    
    @Autowired
    private SubmissionMapper submissionMapper;
    
    @Autowired
    private ProjectProgressMapper projectProgressMapper;
    
    @Autowired
    private StudentMapper studentMapper;

    @Operation(summary = "分页查询项目列表", description = "支持关键词搜索和状态筛选，企业用户可按企业ID过滤")
    @GetMapping("/list")
    public Map<String, Object> getProjectList(
            @Parameter(description = "当前页码", example = "1") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "每页数量", example = "10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态筛选 (0-草稿, 1-待审核, 2-招募中...)") @RequestParam(required = false) String status,
            @Parameter(description = "企业ID，用于企业用户过滤自己的项目") @RequestParam(required = false) String enterpriseId
    ) {
        Page<Project> page = projectService.getProjectList(current, size, keyword, status, enterpriseId);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", page.getRecords());
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        result.put("size", page.getSize());
        return result;
    }

    @Operation(summary = "获取项目详情")
    @GetMapping("/{id}")
    public Map<String, Object> getProjectDetail(@PathVariable Long id) {
        Project project = projectService.getById(id);
        Map<String, Object> result = new HashMap<>();
        if (project != null) {
            result.put("code", 200);
            result.put("data", project);
        } else {
            result.put("code", 404);
            result.put("msg", "项目不存在");
        }
        return result;
    }

    @Operation(summary = "发布新项目", description = "企业用户调用此接口发布实践项目")
    @PostMapping("/publish")
    public Map<String, Object> publishProject(@RequestBody Project project,
                                              @RequestParam Long userId) {
        // 简单校验
        if (project.getTitle() == null || project.getTitle().isEmpty()) {
            Map<String, Object> err = new HashMap<>();
            err.put("code", 400);
            err.put("msg", "项目标题不能为空");
            return err;
        }

        // 【修改点 1】: 接收返回的 Long 类型 ID，而不是 boolean
        Long projectId = projectService.publishProject(project, userId);

        Map<String, Object> result = new HashMap<>();
        if (projectId != null && projectId > 0) {
            result.put("code", 200);
            result.put("msg", "发布成功");
            result.put("data", projectId); // 返回生成的项目ID
        } else {
            result.put("code", 500);
            result.put("msg", "发布失败");
        }
        return result;
    }

    @Operation(summary = "关闭项目", description = "将项目状态改为 CLOSED")
    @PutMapping("/{id}/close")
    public Map<String, Object> closeProject(@PathVariable Long id,
                                            @RequestParam Long userId) { // 【修改点 2】: 增加 userId 参数
        // 【修改点 3】: 调用时传入 userId
        boolean success = projectService.closeProject(id, userId);

        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("code", 200);
            result.put("msg", "项目已关闭");
        } else {
            result.put("code", 400);
            result.put("msg", "关闭失败，可能项目不存在、已结束或无权操作");
        }
        return result;
    }

    @Operation(summary = "删除项目", description = "物理删除项目 (谨慎使用)")
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteProject(@PathVariable Long id) {
        boolean success = projectService.removeById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("msg", success ? "删除成功" : "删除失败");
        return result;
    }
    
    @Operation(summary = "企业审核报名申请", description = "企业用户审核学生的报名申请")
    @PostMapping("/application/audit")
    public Map<String, Object> auditApplication(@RequestBody AuditDTO dto) {
        try {
            if (dto.getPass() == null || (dto.getPass() != 1 && dto.getPass() != 0)) {
                Map<String, Object> err = new HashMap<>();
                err.put("code", 400);
                err.put("msg", "审核状态必须为 0(拒绝) 或 1(通过)");
                return err;
            }
            
            // 调用服务层的审核方法
            applicationService.auditApplication(dto.getAppId(), dto.getPass(), dto.getReason());
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("msg", (dto.getPass() == 1) ? "审核通过" : "已拒绝");
            return result;
        } catch (Exception e) {
            Map<String, Object> err = new HashMap<>();
            err.put("code", 500);
            err.put("msg", "审核失败：" + e.getMessage());
            return err;
        }
    }
    
    @Operation(summary = "查看学生上传的项目成果", description = "企业用户查看学生上传的项目成果")
    @GetMapping("/submission")
    public Map<String, Object> getSubmission(
            @Parameter(description = "项目ID") @RequestParam Long projectId,
            @Parameter(description = "学生ID") @RequestParam Long studentId) {
        try {
            if (projectId == null || studentId == null) {
                Map<String, Object> err = new HashMap<>();
                err.put("code", 400);
                err.put("msg", "项目ID和学生ID不能为空");
                return err;
            }
            
            // 查询提交记录，按提交时间降序排列，获取最新的一条
            LambdaQueryWrapper<Submission> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Submission::getProjectId, projectId)
                    .eq(Submission::getStudentId, studentId)
                    .orderByDesc(Submission::getSubmitTime)
                    .last("LIMIT 1");
            
            Submission submission = submissionMapper.selectOne(queryWrapper);
            
            Map<String, Object> result = new HashMap<>();
            if (submission != null) {
                result.put("code", 200);
                result.put("data", submission);
            } else {
                result.put("code", 404);
                result.put("msg", "未找到上传记录");
            }
            return result;
            
        } catch (Exception e) {
            Map<String, Object> err = new HashMap<>();
            err.put("code", 500);
            err.put("msg", "查询失败：" + e.getMessage());
            return err;
        }
    }

    /**
     * 查询学生项目进度（包含历史记录）
     */
    @GetMapping("/student-progress")
    public Map<String, Object> getStudentProgress(@RequestParam("projectId") Long projectId) {
        try {
            if (projectId == null) {
                Map<String, Object> err = new HashMap<>();
                err.put("code", 400);
                err.put("msg", "项目ID不能为空");
                return err;
            }
            
            // 查询所有学生的进度记录，按创建时间降序排列（最新的在前面）
            LambdaQueryWrapper<ProjectProgress> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ProjectProgress::getProjectId, projectId)
                    .orderByDesc(ProjectProgress::getCreateTime);
            
            List<ProjectProgress> allProgresses = projectProgressMapper.selectList(queryWrapper);
            
            // 如果没有进度记录，返回空列表
            if (allProgresses == null || allProgresses.isEmpty()) {
                Map<String, Object> result = new HashMap<>();
                result.put("code", 200);
                result.put("data", new ArrayList<>());
                return result;
            }
            
            // 按学生分组，获取每个学生的最新进度和历史记录
            Map<Long, Map<String, Object>> studentMap = new HashMap<>();
            
            for (ProjectProgress progress : allProgresses) {
                Long studentId = progress.getStudentId();
                
                if (!studentMap.containsKey(studentId)) {
                    // 创建学生记录（包含最新进度）
                    Map<String, Object> studentItem = new HashMap<>();
                    studentItem.put("studentId", studentId);
                    studentItem.put("projectId", projectId); // 添加项目ID
                    
                    // 查询学生姓名
                    Student student = studentMapper.selectById(studentId);
                    String studentName = student != null ? student.getName() : "未知学生";
                    studentItem.put("studentName", studentName);
                    
                    // 查询学生上传的项目文件
                    LambdaQueryWrapper<Submission> submissionQueryWrapper = new LambdaQueryWrapper<>();
                    submissionQueryWrapper.eq(Submission::getProjectId, projectId)
                            .eq(Submission::getStudentId, studentId)
                            .orderByDesc(Submission::getSubmitTime)
                            .last("LIMIT 1");
                    
                    Submission submission = submissionMapper.selectOne(submissionQueryWrapper);
                    if (submission != null) {
                        studentItem.put("submission", submission);
                    }
                    
                    // 初始化历史记录列表
                    List<Map<String, Object>> history = new ArrayList<>();
                    studentItem.put("history", history);
                    
                    studentMap.put(studentId, studentItem);
                }
                
                Map<String, Object> studentItem = studentMap.get(studentId);
                
                // 创建历史记录项
                Map<String, Object> historyItem = new HashMap<>();
                historyItem.put("progress", progress.getProgress());
                historyItem.put("progressPercentage", progress.getProgressPercentage());
                historyItem.put("status", progress.getStatus());
                historyItem.put("createTime", progress.getCreateTime() != null ? 
                    progress.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
                
                List<Map<String, Object>> history = (List<Map<String, Object>>) studentItem.get("history");
                history.add(historyItem);
                
                // 如果是最新的进度记录（第一条），设置为当前进度
                if (history.size() == 1) {
                    studentItem.put("progress", progress.getProgress());
                    studentItem.put("progressPercentage", progress.getProgressPercentage());
                    studentItem.put("status", progress.getStatus());
                    studentItem.put("lastUpdateTime", progress.getCreateTime() != null ? 
                        progress.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
                }
            }
            
            // 转换为列表返回
            List<Map<String, Object>> resultData = new ArrayList<>(studentMap.values());
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("data", resultData);
            return result;
            
        } catch (Exception e) {
            Map<String, Object> err = new HashMap<>();
            err.put("code", 500);
            err.put("msg", "查询失败：" + e.getMessage());
            return err;
        }
    }
    
    // 审核请求 DTO
    static class AuditDTO {
        private Long appId;
        private Integer pass;
        private String reason;
        
        public Long getAppId() { return appId; }
        public void setAppId(Long appId) { this.appId = appId; }
        public Integer getPass() { return pass; }
        public void setPass(Integer pass) { this.pass = pass; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}
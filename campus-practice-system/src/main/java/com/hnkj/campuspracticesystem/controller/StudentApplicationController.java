package com.hnkj.campuspracticesystem.controller;

import com.hnkj.campuspracticesystem.common.ResultVO;
import com.hnkj.campuspracticesystem.entity.Application;
import com.hnkj.campuspracticesystem.service.StudentApplicationService;
import com.hnkj.campuspracticesystem.vo.ApplicationVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;

import java.util.List;

@RestController
@RequestMapping("/student/application")
@Tag(name = "学生报名", description = "学生报名相关接口")
public class StudentApplicationController {

    @Autowired
    private StudentApplicationService applicationService;

    /**
     * 1. 学生报名接口
     * URL: POST /student/application/apply
     * Body: {"projectId": 1, "studentId": 1, "resumeUrl": "...", "coverLetter": "..."}
     */
    @PostMapping("/apply")
    public ResultVO<String> apply(@RequestBody ApplyRequest request) {
        try {
            // 简单校验
            if (request.getProjectId() == null || request.getStudentId() == null) {
                return ResultVO.error("项目ID和学生ID不能为空");
            }

            // 调用 Service (Service 内部已处理事务和异常)
            return applicationService.apply(request.getProjectId(), request.getStudentId(), request.getResumeUrl(), request.getCoverLetter());

        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error("报名失败：" + e.getMessage());
        }
    }

    /**
     * 2. 查看“我的报名”列表
     * URL: GET /api/application/my-list?studentId=1
     */
    @GetMapping("/my-list")
    public ResultVO<List<ApplicationVO>> getMyList(@RequestParam Long studentId) {
        try {
            if (studentId == null) {
                return ResultVO.error("学生ID不能为空");
            }
            List<ApplicationVO> list = applicationService.getMyApplications(studentId);
            return ResultVO.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error("获取列表失败：" + e.getMessage());
        }
    }

    /**
     * 3. 取消报名
     * URL: POST /api/application/cancel?appId=1&studentId=1
     */
    @PostMapping("/cancel")
    public ResultVO<String> cancel(@RequestParam Long appId, @RequestParam Long studentId) {
        try {
            if (appId == null || studentId == null) {
                return ResultVO.error("申请ID和学生ID不能为空");
            }

            boolean success = applicationService.cancelApplication(appId, studentId);
            if (success) {
                return ResultVO.success("取消成功");
            } else {
                return ResultVO.error("取消失败");
            }
        } catch (Exception e) {
            // Service 抛出的 BusinessException 会在这里被捕获
            e.printStackTrace();
            return ResultVO.error("取消失败：" + e.getMessage());
        }
    }

    /**
     * 4. 删除报名记录
     * URL: DELETE /student/application/delete?appId=1&studentId=1
     */
    @DeleteMapping("/delete")
    public ResultVO<String> deleteApplication(@RequestParam Long appId, @RequestParam Long studentId) {
        try {
            if (appId == null || studentId == null) {
                return ResultVO.error("申请ID和学生ID不能为空");
            }
            
            // 验证申请是否属于该学生
            Application application = applicationService.getApplicationById(appId);
            if (application == null) {
                return ResultVO.error("申请记录不存在");
            }
            if (!studentId.equals(application.getStudentId())) {
                return ResultVO.error("无权删除他人的申请记录");
            }
            
            // 删除申请记录（同时会删除相关的提交记录和进度记录）
            boolean success = applicationService.deleteApplication(appId, studentId);
            if (success) {
                return ResultVO.success("删除成功");
            } else {
                return ResultVO.error("删除失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error("删除失败：" + e.getMessage());
        }
    }

    /**
     * 5. 上传项目成果
     * URL: POST /student/application/upload
     * FormData: 
     * - applicationId: 申请ID
     * - description: 项目描述
     * - projectUrl: 项目链接（可选）
     * - projectFile: 项目文件（可选）
     */
    @PostMapping("/upload")
    public ResultVO<String> uploadProject(
            @RequestParam Long applicationId,
            @RequestParam String description,
            @RequestParam(required = false) String projectUrl,
            @RequestParam(required = false) MultipartFile projectFile) {
        try {
            if (applicationId == null || description == null || description.trim().isEmpty()) {
                return ResultVO.error("申请ID和项目描述不能为空");
            }

            // 验证申请是否存在且状态为已通过
            Application application = applicationService.getApplicationById(applicationId);
            if (application == null) {
                return ResultVO.error("申请记录不存在");
            }
            if (application.getStatus() != 1 && !"APPROVED".equals(application.getStatus())) {
                return ResultVO.error("只有已通过的申请才能上传项目成果");
            }

            // 处理文件上传
            String fileUrl = null;
            if (projectFile != null && !projectFile.isEmpty()) {
                // 创建上传目录（使用绝对路径）
                String uploadDir = System.getProperty("user.dir") + "/uploads/projects/";
                File dir = new File(uploadDir);
                if (!dir.exists()) {
                    dir.mkdirs();
                }

                // 生成唯一文件名
                String originalFilename = projectFile.getOriginalFilename();
                String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
                String uniqueFilename = UUID.randomUUID() + fileExtension;
                String filePath = uploadDir + uniqueFilename;

                // 保存文件
                projectFile.transferTo(new File(filePath));
                fileUrl = "/uploads/projects/" + uniqueFilename;
            }

            // 打印上传信息，便于调试
            System.out.println("开始上传项目 - applicationId: " + applicationId);
            System.out.println("项目ID: " + application.getProjectId());
            System.out.println("学生ID: " + application.getStudentId());
            System.out.println("文件路径: " + fileUrl);
            
            // 调用服务层保存提交记录
            boolean success = applicationService.uploadProject(
                    applicationId,
                    application.getProjectId(),
                    application.getStudentId(),
                    description,
                    projectUrl,
                    fileUrl
            );

            if (success) {
                System.out.println("上传成功 - projectId: " + application.getProjectId() + ", studentId: " + application.getStudentId());
                return ResultVO.success("项目上传成功");
            } else {
                System.out.println("上传失败");
                return ResultVO.error("项目上传失败");
            }

        } catch (IOException e) {
            e.printStackTrace();
            return ResultVO.error("文件上传失败：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error("上传失败：" + e.getMessage());
        }
    }

    // ================= 内部静态类 (用于接收 Body 参数) =================

    /**
     * 报名请求体封装类
     * 前端发送 JSON 时自动映射到这里
     */
    public static class ApplyRequest {
        private Long projectId;
        private Long studentId;
        private String resumeUrl;
        private String coverLetter;

        public Long getProjectId() { return projectId; }
        public void setProjectId(Long projectId) { this.projectId = projectId; }

        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }

        public String getResumeUrl() { return resumeUrl; }
        public void setResumeUrl(String resumeUrl) { this.resumeUrl = resumeUrl; }

        public String getCoverLetter() { return coverLetter; }
        public void setCoverLetter(String coverLetter) { this.coverLetter = coverLetter; }
    }
}
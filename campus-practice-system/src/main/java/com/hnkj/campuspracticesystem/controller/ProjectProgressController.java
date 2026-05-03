package com.hnkj.campuspracticesystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hnkj.campuspracticesystem.entity.ProjectProgress;
import com.hnkj.campuspracticesystem.mapper.ProjectProgressMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/project-progress")
public class ProjectProgressController {

    @Autowired
    private ProjectProgressMapper progressMapper;

    /**
     * 提交项目进度（支持历史记录，进度只能增加不能倒退）
     */
    @PostMapping("")
    public Map<String, Object> submitProgress(@RequestBody ProjectProgress progress) {
        try {
            System.out.println("开始提交进度 - projectId: " + progress.getProjectId() + ", studentId: " + progress.getStudentId() + ", 进度百分比: " + progress.getProgressPercentage());
            
            // 参数校验
            if (progress.getProjectId() == null || progress.getStudentId() == null) {
                System.out.println("参数校验失败：项目ID或学生ID为空");
                Map<String, Object> err = new HashMap<>();
                err.put("code", 400);
                err.put("msg", "项目ID和学生ID不能为空");
                return err;
            }

            // 查询最新的进度记录
            LambdaQueryWrapper<ProjectProgress> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ProjectProgress::getProjectId, progress.getProjectId())
                    .eq(ProjectProgress::getStudentId, progress.getStudentId())
                    .orderByDesc(ProjectProgress::getCreateTime)
                    .last("LIMIT 1");

            ProjectProgress latestProgress = progressMapper.selectOne(queryWrapper);
            System.out.println("查询最新进度记录：" + (latestProgress != null ? "存在，进度百分比: " + latestProgress.getProgressPercentage() : "不存在"));

            // 检查进度是否倒退
            if (latestProgress != null && progress.getProgressPercentage() != null) {
                Integer latestPercentage = latestProgress.getProgressPercentage();
                if (latestPercentage != null && progress.getProgressPercentage() < latestPercentage) {
                    System.out.println("进度倒退：最新进度 " + latestPercentage + "%，新进度 " + progress.getProgressPercentage() + "%");
                    Map<String, Object> err = new HashMap<>();
                    err.put("code", 400);
                    err.put("msg", "进度只能增加不能倒退，请确保新进度大于等于当前进度");
                    return err;
                }
            }

            LocalDateTime now = LocalDateTime.now();

            // 创建新的进度记录（支持历史记录）
            progress.setCreateTime(now);
            progress.setUpdateTime(now);
            progress.setLastUpdateTime(now);
            progressMapper.insert(progress);
            System.out.println("创建新进度记录成功");

            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("msg", "进度提交成功");
            return result;

        } catch (Exception e) {
            System.out.println("提交进度失败：" + e.getMessage());
            e.printStackTrace();
            Map<String, Object> err = new HashMap<>();
            err.put("code", 500);
            err.put("msg", "提交失败：" + e.getMessage());
            return err;
        }
    }
}
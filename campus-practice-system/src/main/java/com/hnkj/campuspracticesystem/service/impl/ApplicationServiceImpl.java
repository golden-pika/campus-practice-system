package com.hnkj.campuspracticesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hnkj.campuspracticesystem.dto.ApplyDTO;
import com.hnkj.campuspracticesystem.entity.Application;
import com.hnkj.campuspracticesystem.entity.Project;
import com.hnkj.campuspracticesystem.entity.Student;
import com.hnkj.campuspracticesystem.mapper.ApplicationMapper;
import com.hnkj.campuspracticesystem.mapper.ProjectMapper;
import com.hnkj.campuspracticesystem.mapper.StudentMapper;
import com.hnkj.campuspracticesystem.service.ApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ApplicationServiceImpl implements ApplicationService {

    @Autowired
    private ApplicationMapper applicationMapper;

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private StudentMapper studentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void apply(ApplyDTO dto) {
        System.out.println(">>> [DB] 收到报名请求，准备入库...");

        // 1. 【新增】先检查是否已经报名过，避免 DuplicateKeyException
        LambdaQueryWrapper<Application> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(Application::getProjectId, dto.getProjectId())
                .eq(Application::getStudentId, dto.getStudentId());

        Long count = applicationMapper.selectCount(checkWrapper);
        if (count > 0) {
            throw new RuntimeException("您已报名过该项目，请勿重复报名！");
        }

        // 2. 构建新记录
        Application application = new Application();
        application.setProjectId(dto.getProjectId());
        application.setStudentId(dto.getStudentId());
        application.setResumeUrl(dto.getResumeUrl());
        application.setCoverLetter(dto.getCoverLetter());
        application.setStatus(0); // 0: 待审核
        application.setApplyTime(LocalDateTime.now());

        // 3. 执行插入
        int rows = applicationMapper.insert(application);
        if (rows > 0) {
            System.out.println(">>> [DB] 报名成功！生成记录 ID: " + application.getId());
        } else {
            throw new RuntimeException("报名失败，数据库写入无影响行。");
        }
    }

    @Override
    public List<Application> getMyApplications(Long studentId) {
        System.out.println(">>> [DB] 查询学生ID: " + studentId + " 的记录并填充名称...");

        // 1. 查询申请列表
        LambdaQueryWrapper<Application> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Application::getStudentId, studentId)
                .orderByDesc(Application::getApplyTime);
        List<Application> appList = applicationMapper.selectList(wrapper);
        System.out.println(">>> [DEBUG] 返回给前端的数据：" + appList);

        if (appList == null || appList.isEmpty()) {
            return appList;
        }

        // 2. 提取 ID 列表
        List<Long> projectIds = appList.stream()
                .map(Application::getProjectId)
                .distinct()
                .collect(Collectors.toList());

        List<Long> studentIds = appList.stream()
                .map(Application::getStudentId)
                .distinct()
                .collect(Collectors.toList());

        // 3. 查询项目信息 (使用安全的 toMap 防止 name 为 null)
        Map<Long, String> projectMap = new HashMap<>();
        if (!projectIds.isEmpty()) {
            LambdaQueryWrapper<Project> pWrapper = new LambdaQueryWrapper<>();
            pWrapper.in(Project::getId, projectIds);
            List<Project> projects = projectMapper.selectList(pWrapper);

            // 【修复 NPE】如果数据库 name 字段为 null，给予默认值
            projectMap = projects.stream()
                    .collect(Collectors.toMap(
                            Project::getId,
                            p -> (p.getName() != null ? p.getName() : "未知项目"),
                            (existing, replacement) -> existing,
                            HashMap::new
                    ));
        }

        // 4. 查询学生信息 (同样处理 null)
        Map<Long, String> studentMap = new HashMap<>();
        if (!studentIds.isEmpty()) {
            LambdaQueryWrapper<Student> sWrapper = new LambdaQueryWrapper<>();
            sWrapper.in(Student::getId, studentIds);
            List<Student> students = studentMapper.selectList(sWrapper);

            studentMap = students.stream()
                    .collect(Collectors.toMap(
                            Student::getId,
                            s -> (s.getName() != null ? s.getName() : "未知学生"),
                            (existing, replacement) -> existing,
                            HashMap::new
                    ));
        }

        // 5. 填充数据回列表
        for (Application app : appList) {
            app.setProjectName(projectMap.getOrDefault(app.getProjectId(), "未知项目"));
            app.setStudentName(studentMap.getOrDefault(app.getStudentId(), "未知学生"));
        }

        return appList;
    }
}
package com.hnkj.campuspracticesystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hnkj.campuspracticesystem.entity.CreditScoreRecord;
import com.hnkj.campuspracticesystem.entity.Student;
import com.hnkj.campuspracticesystem.mapper.CreditScoreRecordMapper;
import com.hnkj.campuspracticesystem.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private CreditScoreRecordMapper creditScoreRecordMapper;

    /**
     * 根据学生ID获取学生信息
     */
    @GetMapping("/{id}")
    public Map<String, Object> getStudentById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Student student = studentService.getById(id);
            if (student == null) {
                result.put("code", 404);
                result.put("msg", "学生信息不存在");
            } else {
                result.put("code", 200);
                result.put("data", student);
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取学生信息失败：" + e.getMessage());
        }
        
        return result;
    }

    /**
     * 更新学生信息
     */
    @PutMapping("/update")
    public Map<String, Object> updateStudent(@RequestBody Student student) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean updated = studentService.updateById(student);
            if (updated) {
                result.put("code", 200);
                result.put("msg", "学生信息更新成功");
            } else {
                result.put("code", 500);
                result.put("msg", "学生信息更新失败");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "学生信息更新失败：" + e.getMessage());
        }
        
        return result;
    }

    /**
     * 更新学生信用分
     */
    @PutMapping("/credit-score")
    public Map<String, Object> updateCreditScore(@RequestParam Long studentId, @RequestParam Integer scoreChange) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Student student = studentService.getById(studentId);
            if (student == null) {
                result.put("code", 404);
                result.put("msg", "学生信息不存在");
                return result;
            }
            
            // 获取当前信用分，如果为null则设为初始值95
            Integer currentScore = student.getCreditScore();
            if (currentScore == null) {
                currentScore = 95;
            }
            
            // 计算新的信用分，确保在0-100范围内
            Integer newScore = currentScore + scoreChange;
            if (newScore < 0) {
                newScore = 0;
            } else if (newScore > 100) {
                newScore = 100;
            }
            
            // 更新信用分
            student.setCreditScore(newScore);
            studentService.updateById(student);
            
            // 创建信用分记录
            CreditScoreRecord record = new CreditScoreRecord();
            record.setStudentId(studentId);
            record.setScoreChange(scoreChange);
            record.setReason(scoreChange > 0 ? "项目完成获得信用分" : "项目失败扣除信用分");
            record.setSource("企业项目");
            record.setCreateTime(LocalDateTime.now());
            creditScoreRecordMapper.insert(record);
            
            result.put("code", 200);
            result.put("msg", "信用分更新成功");
            result.put("data", newScore);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "信用分更新失败：" + e.getMessage());
        }
        
        return result;
    }

    /**
     * 获取学生信用分记录
     */
    @GetMapping("/{id}/credit-score-records")
    public Map<String, Object> getCreditScoreRecords(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 查询学生信用分记录
            List<CreditScoreRecord> records = creditScoreRecordMapper.selectList(
                    new LambdaQueryWrapper<CreditScoreRecord>()
                            .eq(CreditScoreRecord::getStudentId, id)
                            .orderByDesc(CreditScoreRecord::getCreateTime)
            );
            
            result.put("code", 200);
            result.put("data", records);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取信用分记录失败：" + e.getMessage());
        }
        
        return result;
    }
}

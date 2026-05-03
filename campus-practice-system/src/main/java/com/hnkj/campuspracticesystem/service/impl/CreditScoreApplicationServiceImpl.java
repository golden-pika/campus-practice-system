package com.hnkj.campuspracticesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hnkj.campuspracticesystem.entity.CreditScoreApplication;
import com.hnkj.campuspracticesystem.entity.CreditScoreRecord;
import com.hnkj.campuspracticesystem.entity.Student;
import com.hnkj.campuspracticesystem.mapper.CreditScoreApplicationMapper;
import com.hnkj.campuspracticesystem.mapper.CreditScoreRecordMapper;
import com.hnkj.campuspracticesystem.mapper.StudentMapper;
import com.hnkj.campuspracticesystem.service.CreditScoreApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CreditScoreApplicationServiceImpl extends ServiceImpl<CreditScoreApplicationMapper, CreditScoreApplication> implements CreditScoreApplicationService {

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private CreditScoreRecordMapper creditScoreRecordMapper;

    @Override
    public Map<String, Object> applyCreditScore(CreditScoreApplication application) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 设置申请时间和初始状态
            application.setCreateTime(LocalDateTime.now());
            application.setStatus(0);
            
            // 保存申请
            save(application);
            
            result.put("code", 200);
            result.put("msg", "信用分恢复申请提交成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "信用分恢复申请提交失败：" + e.getMessage());
        }
        
        return result;
    }

    @Transactional
    @Override
    public Map<String, Object> auditCreditScoreApplication(Long id, Integer status, String auditReason, Integer recoverAmount) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取申请信息
            CreditScoreApplication application = getById(id);
            if (application == null) {
                result.put("code", 404);
                result.put("msg", "申请信息不存在");
                return result;
            }
            
            // 更新审核状态
            application.setStatus(status);
            application.setAuditTime(LocalDateTime.now());
            application.setAuditReason(auditReason);
            updateById(application);
            
            // 如果审核通过，恢复信用分
            if (status == 1) {
                Student student = studentMapper.selectById(application.getStudentId());
                if (student != null) {
                    // 获取当前信用分，如果为null则设为初始值95
                    Integer currentScore = student.getCreditScore();
                    if (currentScore == null) {
                        currentScore = 95;
                    }
                    
                    // 恢复指定数量的信用分
                    Integer newScore = currentScore + recoverAmount;
                    if (newScore > 100) {
                        newScore = 100;
                    }
                    
                    // 更新学生信用分
                    student.setCreditScore(newScore);
                    studentMapper.updateById(student);
                    
                    // 创建信用分记录
                    CreditScoreRecord record = new CreditScoreRecord();
                    record.setStudentId(application.getStudentId());
                    record.setScoreChange(recoverAmount);
                    record.setReason("信用分恢复申请审核通过");
                    record.setSource("信用分恢复");
                    record.setCreateTime(LocalDateTime.now());
                    creditScoreRecordMapper.insert(record);
                }
            }
            
            result.put("code", 200);
            result.put("msg", "审核成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "审核失败：" + e.getMessage());
        }
        
        return result;
    }
}

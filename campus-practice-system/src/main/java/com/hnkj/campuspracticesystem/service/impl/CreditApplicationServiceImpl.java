package com.hnkj.campuspracticesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hnkj.campuspracticesystem.entity.CreditApplication;
import com.hnkj.campuspracticesystem.entity.CreditRecord;
import com.hnkj.campuspracticesystem.entity.CreditScoreRecord;
import com.hnkj.campuspracticesystem.entity.Enterprise;
import com.hnkj.campuspracticesystem.entity.Student;
import com.hnkj.campuspracticesystem.mapper.CreditApplicationMapper;
import com.hnkj.campuspracticesystem.mapper.CreditRecordMapper;
import com.hnkj.campuspracticesystem.mapper.CreditScoreRecordMapper;
import com.hnkj.campuspracticesystem.service.CreditApplicationService;
import com.hnkj.campuspracticesystem.mapper.ProjectMapper;
import com.hnkj.campuspracticesystem.mapper.StudentMapper;
import com.hnkj.campuspracticesystem.mapper.EnterpriseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学分申请服务实现类
 */
@Service
public class CreditApplicationServiceImpl extends ServiceImpl<CreditApplicationMapper, CreditApplication> implements CreditApplicationService {

    @Autowired
    private CreditApplicationMapper creditApplicationMapper;
    
    @Autowired
    private CreditRecordMapper creditRecordMapper;
    
    @Autowired
    private ProjectMapper projectMapper;
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private CreditScoreRecordMapper creditScoreRecordMapper;
    
    @Autowired
    private EnterpriseMapper enterpriseMapper;

    @Override
    public Map<String, Object> applyCredit(CreditApplication application) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 设置申请状态为待审核
            application.setStatus(0);
            
            // 保存申请
            boolean saved = creditApplicationMapper.insert(application) > 0;
            
            if (saved) {
                result.put("code", 200);
                result.put("msg", "学分申请提交成功");
            } else {
                result.put("code", 500);
                result.put("msg", "学分申请提交失败");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "学分申请提交失败：" + e.getMessage());
        }
        
        return result;
    }

    @Override
    public List<CreditApplication> getCreditApplications(Integer status) {
        LambdaQueryWrapper<CreditApplication> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(CreditApplication::getStatus, status);
        }
        
        // 按创建时间倒序排列
        wrapper.orderByDesc(CreditApplication::getCreateTime);
        
        return creditApplicationMapper.selectList(wrapper);
    }

    @Transactional
    @Override
    public Map<String, Object> auditCreditApplication(Long id, Integer status, String auditReason) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取申请信息
            CreditApplication application = creditApplicationMapper.selectById(id);
            if (application == null) {
                result.put("code", 404);
                result.put("msg", "学分申请不存在");
                return result;
            }
            
            // 更新审核状态
            application.setStatus(status);
            application.setAuditTime(LocalDateTime.now());
            application.setAuditReason(auditReason);
            
            boolean updated = creditApplicationMapper.updateById(application) > 0;
            
            if (!updated) {
                result.put("code", 500);
                result.put("msg", "审核失败");
                return result;
            }
            
            // 如果审核通过，创建学分记录
            if (status == 1) {
                CreditRecord record = new CreditRecord();
                record.setProjectId(application.getProjectId());
                record.setStudentId(application.getStudentId());
                record.setCreditAmount(application.getCreditAmount());
                record.setAuditTime(application.getAuditTime());
                
                // 获取项目名称作为学分来源
                String projectName = projectMapper.selectById(application.getProjectId()).getTitle();
                record.setSource("项目：" + projectName);
                
                creditRecordMapper.insert(record);
                
                // 如果学生信用分不为100，增加1信用分
                Student student = studentMapper.selectById(application.getStudentId());
                if (student != null && student.getCreditScore() != null && student.getCreditScore() < 100) {
                    // 更新学生信用分
                    student.setCreditScore(student.getCreditScore() + 1);
                    studentMapper.updateById(student);
                    
                    // 创建信用分记录
                    CreditScoreRecord scoreRecord = new CreditScoreRecord();
                    scoreRecord.setStudentId(application.getStudentId());
                    scoreRecord.setScoreChange(1);
                    scoreRecord.setReason("完成企业项目获得信用分");
                    scoreRecord.setSource("企业项目");
                    scoreRecord.setCreateTime(LocalDateTime.now());
                    
                    creditScoreRecordMapper.insert(scoreRecord);
                }
                
                // 如果企业信用分不为100，增加1信用分
                Enterprise enterprise = enterpriseMapper.selectById(application.getEnterpriseId());
                if (enterprise != null && enterprise.getCreditScore() != null && enterprise.getCreditScore() < 100) {
                    // 更新企业信用分
                    enterprise.setCreditScore(enterprise.getCreditScore() + 1);
                    enterpriseMapper.updateById(enterprise);
                }
            }
            
            result.put("code", 200);
            result.put("msg", "审核完成");
            
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "审核失败：" + e.getMessage());
        }
        
        return result;
    }
}

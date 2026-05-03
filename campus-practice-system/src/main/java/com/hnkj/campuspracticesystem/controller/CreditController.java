package com.hnkj.campuspracticesystem.controller;

import com.hnkj.campuspracticesystem.entity.CreditApplication;
import com.hnkj.campuspracticesystem.entity.CreditRecord;
import com.hnkj.campuspracticesystem.service.CreditApplicationService;
import com.hnkj.campuspracticesystem.mapper.CreditRecordMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学分管理控制器
 */
@RestController
@RequestMapping("/credit")
public class CreditController {

    @Autowired
    private CreditApplicationService creditApplicationService;
    
    @Autowired
    private CreditRecordMapper creditRecordMapper;

    /**
     * 企业申请学分
     */
    @PostMapping("/apply")
    public Map<String, Object> applyCredit(@RequestBody CreditApplication application) {
        return creditApplicationService.applyCredit(application);
    }

    /**
     * 获取学分申请列表（管理员审核用）
     */
    @GetMapping("/applications")
    public Map<String, Object> getCreditApplications(
            @RequestParam(required = false) Integer status
    ) {
        List<CreditApplication> applications = creditApplicationService.getCreditApplications(status);
        
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("code", 200);
        result.put("data", applications);
        result.put("total", applications.size());
        
        return result;
    }

    /**
     * 管理员审核学分申请
     */
    @PutMapping("/audit")
    public Map<String, Object> auditCreditApplication(
            @RequestParam Long id,
            @RequestParam Integer status,
            @RequestParam(required = false) String auditReason
    ) {
        return creditApplicationService.auditCreditApplication(id, status, auditReason);
    }

    /**
     * 获取学生学分记录
     */
    @GetMapping("/student/{studentId}")
    public Map<String, Object> getStudentCreditRecords(@PathVariable Long studentId) {
        List<CreditRecord> records = creditRecordMapper.selectList(
                new LambdaQueryWrapper<CreditRecord>()
                        .eq(CreditRecord::getStudentId, studentId)
                        .orderByDesc(CreditRecord::getCreateTime)
        );
        
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("code", 200);
        result.put("data", records);
        
        // 计算总学分
        int totalCredit = records.stream()
                .mapToInt(CreditRecord::getCreditAmount)
                .sum();
        result.put("totalCredit", totalCredit);
        
        return result;
    }
}

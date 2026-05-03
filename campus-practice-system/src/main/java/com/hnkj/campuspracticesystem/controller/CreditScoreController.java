package com.hnkj.campuspracticesystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hnkj.campuspracticesystem.entity.CreditScoreApplication;
import com.hnkj.campuspracticesystem.service.CreditScoreApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/credit-score")
public class CreditScoreController {

    @Autowired
    private CreditScoreApplicationService creditScoreApplicationService;

    private ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 提交信用分恢复申请
     */
    @PostMapping("/apply")
    public Map<String, Object> applyCreditScore(@RequestBody Map<String, Object> requestData) {
        Map<String, Object> result = new java.util.HashMap<>();
        
        try {
            CreditScoreApplication application = new CreditScoreApplication();
            application.setStudentId(Long.parseLong(requestData.get("studentId").toString()));
            application.setApplyReason(requestData.get("applyReason").toString());
            
            // 处理图片数据
            if (requestData.containsKey("images")) {
                Object imagesObj = requestData.get("images");
                if (imagesObj != null) {
                    String imagesJson = objectMapper.writeValueAsString(imagesObj);
                    application.setImages(imagesJson);
                }
            }
            
            return creditScoreApplicationService.applyCreditScore(application);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "提交信用分恢复申请失败：" + e.getMessage());
            return result;
        }
    }

    /**
     * 审核信用分恢复申请
     */
    @PutMapping("/audit")
    public Map<String, Object> auditCreditScoreApplication(
            @RequestParam Long id,
            @RequestParam Integer status,
            @RequestParam(required = false) String auditReason,
            @RequestParam(defaultValue = "1") Integer recoverAmount
    ) {
        return creditScoreApplicationService.auditCreditScoreApplication(id, status, auditReason, recoverAmount);
    }

    /**
     * 获取信用分申请列表
     */
    @GetMapping("/applications")
    public Map<String, Object> getCreditScoreApplications() {
        Map<String, Object> result = new java.util.HashMap<>();
        
        try {
            // 查询所有信用分申请
            java.util.List<CreditScoreApplication> applications = creditScoreApplicationService.list(
                    new LambdaQueryWrapper<CreditScoreApplication>()
                            .orderByDesc(CreditScoreApplication::getCreateTime)
            );
            
            result.put("code", 200);
            result.put("data", applications);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取信用分申请列表失败：" + e.getMessage());
        }
        
        return result;
    }
}

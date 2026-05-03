package com.hnkj.campuspracticesystem.controller;

import com.hnkj.campuspracticesystem.common.ResultVO;
import com.hnkj.campuspracticesystem.entity.EnterpriseReport;
import com.hnkj.campuspracticesystem.service.EnterpriseReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 企业举报控制器
 */
@RestController
@RequestMapping("/api/enterprise")
public class EnterpriseReportController {

    @Autowired
    private EnterpriseReportService enterpriseReportService;

    /**
     * 提交举报
     */
    @PostMapping("/report")
    public ResultVO<String> submitReport(@RequestBody EnterpriseReport report) {
        try {
            enterpriseReportService.submitReport(report);
            return ResultVO.success("举报提交成功");
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error("举报提交失败：" + e.getMessage());
        }
    }

    /**
     * 获取待审核举报列表（管理员使用）
     */
    @GetMapping("/reports/pending")
    public ResultVO<List<EnterpriseReport>> getPendingReports() {
        try {
            List<EnterpriseReport> reports = enterpriseReportService.getPendingReports();
            return ResultVO.success(reports);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error("获取举报列表失败：" + e.getMessage());
        }
    }

    /**
     * 审核举报（管理员使用）
     */
    @PostMapping("/report/audit")
    public ResultVO<String> auditReport(
            @RequestParam Long id,
            @RequestParam Integer status,
            @RequestParam String auditRemark,
            @RequestParam(required = false) String deductScore,
            @RequestParam String adminId) {
        try {
            Integer deductScoreValue = null;
            if (deductScore != null && !deductScore.isEmpty()) {
                deductScoreValue = Integer.parseInt(deductScore);
            }
            // 将字符串adminId转换为Long类型，如果转换失败则使用默认值1
            Long adminIdValue = 1L;
            try {
                adminIdValue = Long.parseLong(adminId);
            } catch (NumberFormatException e) {
                // 使用默认管理员ID
            }
            enterpriseReportService.auditReport(id, status, auditRemark, deductScoreValue, adminIdValue);
            return ResultVO.success("审核成功");
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error("审核失败：" + e.getMessage());
        }
    }
}

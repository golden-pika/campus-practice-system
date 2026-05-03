package com.hnkj.campuspracticesystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hnkj.campuspracticesystem.entity.EnterpriseReport;

import java.util.List;

/**
 * 企业举报服务接口
 */
public interface EnterpriseReportService extends IService<EnterpriseReport> {

    /**
     * 提交举报
     */
    void submitReport(EnterpriseReport report);

    /**
     * 获取待审核举报列表
     */
    List<EnterpriseReport> getPendingReports();

    /**
     * 审核举报
     */
    void auditReport(Long id, Integer status, String auditRemark, Integer deductScore, Long adminId);
}

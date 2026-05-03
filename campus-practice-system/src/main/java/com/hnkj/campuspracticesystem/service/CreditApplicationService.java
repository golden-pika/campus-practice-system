package com.hnkj.campuspracticesystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hnkj.campuspracticesystem.entity.CreditApplication;

import java.util.List;
import java.util.Map;

/**
 * 学分申请服务接口
 */
public interface CreditApplicationService extends IService<CreditApplication> {
    /**
     * 企业申请学分
     */
    Map<String, Object> applyCredit(CreditApplication application);

    /**
     * 获取学分申请列表（管理员审核用）
     */
    List<CreditApplication> getCreditApplications(Integer status);

    /**
     * 管理员审核学分申请
     */
    Map<String, Object> auditCreditApplication(Long id, Integer status, String auditReason);
}

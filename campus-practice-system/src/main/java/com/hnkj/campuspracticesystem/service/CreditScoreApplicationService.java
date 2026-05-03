package com.hnkj.campuspracticesystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hnkj.campuspracticesystem.entity.CreditScoreApplication;

import java.util.Map;

public interface CreditScoreApplicationService extends IService<CreditScoreApplication> {

    Map<String, Object> applyCreditScore(CreditScoreApplication application);

    Map<String, Object> auditCreditScoreApplication(Long id, Integer status, String auditReason, Integer recoverAmount);
}

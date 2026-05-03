package com.hnkj.campuspracticesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hnkj.campuspracticesystem.entity.Enterprise;
import com.hnkj.campuspracticesystem.entity.EnterpriseReport;
import com.hnkj.campuspracticesystem.mapper.EnterpriseMapper;
import com.hnkj.campuspracticesystem.mapper.EnterpriseReportMapper;
import com.hnkj.campuspracticesystem.service.EnterpriseReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 企业举报服务实现类
 */
@Service
public class EnterpriseReportServiceImpl extends ServiceImpl<EnterpriseReportMapper, EnterpriseReport> implements EnterpriseReportService {

    @Autowired
    private EnterpriseMapper enterpriseMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitReport(EnterpriseReport report) {
        report.setStatus(0); // 待审核
        report.setCreateTime(LocalDateTime.now());
        baseMapper.insert(report);
    }

    @Override
    public List<EnterpriseReport> getPendingReports() {
        LambdaQueryWrapper<EnterpriseReport> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EnterpriseReport::getStatus, 0)
                .orderByDesc(EnterpriseReport::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditReport(Long id, Integer status, String auditRemark, Integer deductScore, Long adminId) {
        EnterpriseReport report = baseMapper.selectById(id);
        if (report == null) {
            throw new RuntimeException("举报记录不存在");
        }

        // 更新举报状态
        report.setStatus(status);
        report.setAuditRemark(auditRemark);
        report.setAuditTime(LocalDateTime.now());
        report.setAdminId(adminId);

        // 如果审核通过，扣减企业信用分
        if (status == 1 && deductScore != null && deductScore > 0) {
            Enterprise enterprise = enterpriseMapper.selectById(report.getEnterpriseId());
            if (enterprise != null) {
                Integer currentScore = enterprise.getCreditScore();
                if (currentScore == null) {
                    currentScore = 95; // 默认信用分
                }
                // 扣减信用分，最低为0
                Integer newScore = Math.max(0, currentScore - deductScore);
                enterprise.setCreditScore(newScore);
                enterpriseMapper.updateById(enterprise);
                report.setDeductScore(deductScore);
            }
        }

        baseMapper.updateById(report);
    }
}

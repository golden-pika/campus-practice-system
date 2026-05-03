package com.hnkj.campuspracticesystem.service;

import com.hnkj.campuspracticesystem.common.ResultVO; // 确认你的 ResultVO 路径
import com.baomidou.mybatisplus.extension.service.IService;
import com.hnkj.campuspracticesystem.entity.Application;
import com.hnkj.campuspracticesystem.entity.StudentApplication;
import com.hnkj.campuspracticesystem.vo.ApplicationVO;
import java.util.List;
// 注意：这里是 interface，不是 class，也没有 @Service 注解
public interface StudentApplicationService extends IService<Application> {

    /**
     * 学生报名接口定义
     * 参数必须与实现类完全一致
     */
    ResultVO<String> apply(Long projectId, Long studentId, String resumeUrl, String coverLetter);
    /**
     * 获取学生的所有报名记录
     */
    List<ApplicationVO> getMyApplications(Long studentId);
    List<com.hnkj.campuspracticesystem.vo.ApplicationVO> exportApprovedList(Long projectId);
    
    /**
     * 获取特定项目的所有报名记录
     */
    List<ApplicationVO> getAllByProjectId(Long projectId);

    /**
     * 取消报名
     */
    boolean cancelApplication(Long appId, Long studentId);

    /**
     * 管理员/企业审核报名
     * @param appId 申请ID
     * @param pass 1通过 0拒绝
     * @param reason 理由
     */
    void auditApplication(Long appId, Integer pass, String reason);

    /**
     * 根据ID获取申请记录
     */
    Application getApplicationById(Long applicationId);

    /**
     * 上传项目成果
     */
    boolean uploadProject(Long applicationId, Long projectId, Long studentId, String description, String projectUrl, String fileUrl);
    
    /**
     * 删除报名记录
     */
    boolean deleteApplication(Long appId, Long studentId);
}
package com.hnkj.campuspracticesystem.controller;

import com.hnkj.campuspracticesystem.common.ResultVO;
import com.hnkj.campuspracticesystem.service.StudentApplicationService;
import com.hnkj.campuspracticesystem.vo.ApplicationVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 企业/管理端：报名申请管理控制器
 * 路径前缀：/admin/application
 */
@RestController
@RequestMapping("/admin/application")
@Tag(name = "管理员审核", description = "管理员审核相关接口")
public class ApplicationAdminController {

    @Autowired
    private StudentApplicationService applicationService;

    /**
     * 1. 审核报名申请
     * URL: POST /api/admin/application/audit
     * Body: {"appId": 101, "pass": 1, "reason": "综合素质优秀，予以录用"}
     *
     * @param dto 审核数据传输对象
     * @return 结果
     */
    @PostMapping("/audit")
    public ResultVO<String> audit(@RequestBody AuditDTO dto) {
        try {
            // 参数校验
            if (dto.getAppId() == null) {
                return ResultVO.error("申请ID不能为空");
            }
            if (dto.getPass() == null || (dto.getPass() != 0 && dto.getPass() != 1)) {
                return ResultVO.error("审核状态必须为 0(拒绝) 或 1(通过)");
            }

            // 调用 Service 层逻辑
            // 注意：这里直接调用 Service 的 auditApplication 方法
            applicationService.auditApplication(dto.getAppId(), dto.getPass(), dto.getReason());

            String msg = (dto.getPass() == 1) ? "审核通过" : "已拒绝";
            return ResultVO.success(msg + "成功");

        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error("审核失败：" + e.getMessage());
        }
    }

    /**
     * 2. 导出/查看已通过名单
     * URL: GET /api/admin/application/approved-list?projectId=5
     * 返回该项目下所有状态为“已通过”的学生申请列表
     *
     * @param projectId 项目ID
     * @return 申请列表 VO
     */
    @GetMapping("/approved-list")
    public ResultVO<List<ApplicationVO>> getApprovedList(@RequestParam Long projectId) {
        try {
            if (projectId == null) {
                return ResultVO.error("项目ID不能为空");
            }

            // 调用 Service 获取列表
            // 注意：你需要在 StudentApplicationService 接口和实现类中补充 exportApprovedList 方法
            // 如果还没加，请看下方的【重要补充】部分
            List<ApplicationVO> list = applicationService.exportApprovedList(projectId);

            return ResultVO.success(list);

        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error("获取名单失败：" + e.getMessage());
        }
    }

    /**
     * 3. 查看某项目的全部申请记录 (含待审核、拒绝等)
     * URL: GET /admin/application/list?projectId=5
     */
    @GetMapping("/list")
    public ResultVO<List<ApplicationVO>> getAllApplications(@RequestParam Long projectId) {
        try {
            if (projectId == null) {
                return ResultVO.error("项目ID不能为空");
            }
            // 调用Service层的getAllByProjectId方法查询该项目的所有报名记录
            List<ApplicationVO> list = applicationService.getAllByProjectId(projectId);
            return ResultVO.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error("查询失败：" + e.getMessage());
        }
    }

    // ================= 内部静态类 (如果没有单独的 DTO 文件) =================

    /**
     * 审核请求 DTO
     * 如果项目中已有 com.hnkj.campuspracticesystem.dto.AuditDTO，可删除此类并使用那个
     */
    public static class AuditDTO {
        private Long appId;
        private Integer pass; // 1: 通过, 0: 拒绝
        private String reason; // 审核意见/拒绝理由

        public Long getAppId() { return appId; }
        public void setAppId(Long appId) { this.appId = appId; }

        public Integer getPass() { return pass; }
        public void setPass(Integer pass) { this.pass = pass; }

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}
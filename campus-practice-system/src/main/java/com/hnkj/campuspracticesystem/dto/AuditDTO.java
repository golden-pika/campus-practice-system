package com.hnkj.campuspracticesystem.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

/**
 * 管理端：审核请求参数
 */
@Data
public class AuditDTO {
    @NotNull(message = "申请ID不能为空")
    private Long appId;

    @NotNull(message = "审核结果不能为空")
    private Integer pass; // 1: 通过, 0: 拒绝

    private String reason; // 拒绝理由或通过备注
}
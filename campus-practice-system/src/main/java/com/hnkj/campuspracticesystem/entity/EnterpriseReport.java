package com.hnkj.campuspracticesystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 企业举报实体类
 */
@Data
@TableName("enterprise_report")
public class EnterpriseReport {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 企业ID
     */
    private Long enterpriseId;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 举报理由
     */
    private String reportReason;

    /**
     * 上传的图片URL列表（逗号分隔）
     */
    private String images;

    /**
     * 状态：0-待审核，1-已通过，2-已拒绝
     */
    private Integer status;

    /**
     * 审核意见
     */
    private String auditRemark;

    /**
     * 扣减信用分数量
     */
    private Integer deductScore;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 审核管理员ID
     */
    private Long adminId;
}

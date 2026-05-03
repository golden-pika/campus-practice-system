package com.hnkj.campuspracticesystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_submission")
public class Submission {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long milestoneId;
    private Long projectId;
    private Long studentId;

    private String contentText;
    private String fileUrls; // JSON 数组或逗号分隔

    // 核心创新字段
    private String fileHash; // SHA-256
    private String blockchainTxHash; // 交易哈希
    private LocalDateTime evidenceTime;

    // 0-待验收，1-通过，2-驳回
    private Integer auditStatus;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime submitTime;

    private Long auditorId;
    private LocalDateTime auditTime;
    private String auditComment;
    private Integer score;

    private Integer version; // 版本号
}
package com.hnkj.campuspracticesystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 学分申请表实体类
 */
@Data
@TableName("t_credit_application")
public class CreditApplication {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long projectId;
    private Long studentId;
    private Long enterpriseId;
    private Integer creditAmount;
    private String reason;
    private Integer status; // 0-待审核，1-已通过，2-已拒绝
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    private LocalDateTime auditTime;
    private String auditReason;
}

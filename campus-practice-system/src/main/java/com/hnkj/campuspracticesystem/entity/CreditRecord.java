package com.hnkj.campuspracticesystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 学分记录表实体类
 */
@Data
@TableName("t_credit_record")
public class CreditRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long projectId;
    private Long studentId;
    private Integer creditAmount;
    private String source;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    private LocalDateTime auditTime;
}

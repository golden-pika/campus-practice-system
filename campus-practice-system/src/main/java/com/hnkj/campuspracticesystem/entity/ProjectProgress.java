package com.hnkj.campuspracticesystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 学生项目进度实体类
 */
@Data
@TableName("t_project_progress")
public class ProjectProgress {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long projectId;
    private Long studentId;
    
    // 进度描述
    private String progress;
    
    // 进度百分比 (0-100)
    private Integer progressPercentage;
    
    // 状态：0-未开始，1-进行中，2-已完成，3-暂停
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    // 最后更新时间
    private LocalDateTime lastUpdateTime;
}
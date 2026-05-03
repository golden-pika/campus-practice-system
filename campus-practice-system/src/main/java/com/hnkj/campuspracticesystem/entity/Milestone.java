package com.hnkj.campuspracticesystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_milestone")
public class Milestone {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long projectId;
    private String title;
    private String description;
    private Integer sequenceNum;

    private LocalDate planStartDate;
    private LocalDate planEndDate;

    private String deliverableRequirement;

    // 0-未开始，1-进行中，2-待验收，3-通过，4-驳回
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
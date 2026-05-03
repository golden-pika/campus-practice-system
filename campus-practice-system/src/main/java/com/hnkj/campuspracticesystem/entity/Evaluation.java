package com.hnkj.campuspracticesystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价实体类
 */
@Data
@TableName("evaluation")
public class Evaluation {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 评价类型：1-企业评价学生，2-学生评价企业
     */
    private Integer type;

    /**
     * 评分（1-5分）
     */
    private Integer score;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价者ID
     */
    private Long evaluatorId;

    /**
     * 被评价者ID
     */
    private Long evaluatedId;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
package com.hnkj.campuspracticesystem.entity.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价DTO类，用于前端展示
 */
@Data
public class EvaluationDTO {
    /**
     * 主键ID
     */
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
     * 评价者名称（企业名称）
     */
    private String evaluatorName;

    /**
     * 被评价者ID
     */
    private Long evaluatedId;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
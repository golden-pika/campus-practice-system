package com.hnkj.campuspracticesystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hnkj.campuspracticesystem.entity.Evaluation;
import com.hnkj.campuspracticesystem.entity.dto.EvaluationDTO;

import java.util.List;

/**
 * 评价服务接口
 */
public interface EvaluationService extends IService<Evaluation> {

    /**
     * 提交评价
     */
    void submitEvaluation(Evaluation evaluation);

    /**
     * 根据项目ID查询评价列表
     */
    List<Evaluation> getEvaluationsByProjectId(Long projectId);

    /**
     * 根据评价者ID查询评价列表
     */
    List<Evaluation> getEvaluationsByEvaluatorId(Long evaluatorId);

    /**
     * 根据被评价者ID查询评价列表
     */
    List<Evaluation> getEvaluationsByEvaluatedId(Long evaluatedId);

    /**
     * 根据评价类型查询评价列表
     */
    List<Evaluation> getEvaluationsByType(Integer type);

    /**
     * 根据学生ID查询评价列表（包含企业名称和项目名称）
     */
    List<EvaluationDTO> getEvaluationsByStudentId(Long studentId);

    /**
     * 根据企业ID查询评价列表（包含学生姓名和项目名称）
     */
    List<EvaluationDTO> getEvaluationsByEnterpriseId(Long enterpriseId);
}
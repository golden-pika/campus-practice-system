package com.hnkj.campuspracticesystem.controller;

import com.hnkj.campuspracticesystem.common.ResultVO;
import com.hnkj.campuspracticesystem.entity.Evaluation;
import com.hnkj.campuspracticesystem.entity.dto.EvaluationDTO;
import com.hnkj.campuspracticesystem.service.EvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评价控制器
 */
@RestController
@RequestMapping("/api/evaluation")
public class EvaluationController {

    @Autowired
    private EvaluationService evaluationService;

    /**
     * 提交评价
     */
    @PostMapping("/submit")
    public ResultVO<String> submitEvaluation(@RequestBody Evaluation evaluation) {
        try {
            evaluationService.submitEvaluation(evaluation);
            return ResultVO.success("评价提交成功");
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error("评价提交失败：" + e.getMessage());
        }
    }

    /**
     * 根据项目ID查询评价列表
     */
    @GetMapping("/project/{projectId}")
    public ResultVO<List<Evaluation>> getEvaluationsByProjectId(@PathVariable Long projectId) {
        try {
            List<Evaluation> evaluations = evaluationService.getEvaluationsByProjectId(projectId);
            return ResultVO.success(evaluations);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error("获取评价列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据评价者ID查询评价列表
     */
    @GetMapping("/evaluator/{evaluatorId}")
    public ResultVO<List<Evaluation>> getEvaluationsByEvaluatorId(@PathVariable Long evaluatorId) {
        try {
            List<Evaluation> evaluations = evaluationService.getEvaluationsByEvaluatorId(evaluatorId);
            return ResultVO.success(evaluations);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error("获取评价列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据被评价者ID查询评价列表
     */
    @GetMapping("/evaluated/{evaluatedId}")
    public ResultVO<List<Evaluation>> getEvaluationsByEvaluatedId(@PathVariable Long evaluatedId) {
        try {
            List<Evaluation> evaluations = evaluationService.getEvaluationsByEvaluatedId(evaluatedId);
            return ResultVO.success(evaluations);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error("获取评价列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据评价类型查询评价列表
     */
    @GetMapping("/type/{type}")
    public ResultVO<List<Evaluation>> getEvaluationsByType(@PathVariable Integer type) {
        try {
            List<Evaluation> evaluations = evaluationService.getEvaluationsByType(type);
            return ResultVO.success(evaluations);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error("获取评价列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据学生ID查询评价列表（包含企业名称和项目名称）
     */
    @GetMapping("/student/{studentId}")
    public ResultVO<List<EvaluationDTO>> getEvaluationsByStudentId(@PathVariable Long studentId) {
        try {
            List<EvaluationDTO> evaluations = evaluationService.getEvaluationsByStudentId(studentId);
            return ResultVO.success(evaluations);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error("获取评价列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据企业ID查询评价列表（包含学生姓名和项目名称）
     */
    @GetMapping("/enterprise/{enterpriseId}")
    public ResultVO<List<EvaluationDTO>> getEvaluationsByEnterpriseId(@PathVariable Long enterpriseId) {
        try {
            List<EvaluationDTO> evaluations = evaluationService.getEvaluationsByEnterpriseId(enterpriseId);
            return ResultVO.success(evaluations);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error("获取评价列表失败：" + e.getMessage());
        }
    }
}
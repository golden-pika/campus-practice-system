package com.hnkj.campuspracticesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hnkj.campuspracticesystem.entity.Evaluation;
import com.hnkj.campuspracticesystem.entity.dto.EvaluationDTO;
import com.hnkj.campuspracticesystem.mapper.EvaluationMapper;
import com.hnkj.campuspracticesystem.service.EvaluationService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评价服务实现类
 */
@Service
public class EvaluationServiceImpl extends ServiceImpl<EvaluationMapper, Evaluation> implements EvaluationService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitEvaluation(Evaluation evaluation) {
        evaluation.setCreateTime(LocalDateTime.now());
        baseMapper.insert(evaluation);
    }

    @Override
    public List<Evaluation> getEvaluationsByProjectId(Long projectId) {
        LambdaQueryWrapper<Evaluation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Evaluation::getProjectId, projectId)
                .orderByDesc(Evaluation::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<Evaluation> getEvaluationsByEvaluatorId(Long evaluatorId) {
        LambdaQueryWrapper<Evaluation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Evaluation::getEvaluatorId, evaluatorId)
                .orderByDesc(Evaluation::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<Evaluation> getEvaluationsByEvaluatedId(Long evaluatedId) {
        LambdaQueryWrapper<Evaluation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Evaluation::getEvaluatedId, evaluatedId)
                .orderByDesc(Evaluation::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<Evaluation> getEvaluationsByType(Integer type) {
        LambdaQueryWrapper<Evaluation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Evaluation::getType, type)
                .orderByDesc(Evaluation::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<EvaluationDTO> getEvaluationsByStudentId(Long studentId) {
        String sql = "SELECT e.id, e.type, e.score, e.content, e.evaluator_id, e.evaluated_id, e.project_id, e.create_time, " +
                "ent.name as evaluatorName, p.title as projectName " +
                "FROM evaluation e " +
                "LEFT JOIN enterprise ent ON e.evaluator_id = ent.id " +
                "LEFT JOIN project p ON e.project_id = p.id " +
                "WHERE e.evaluated_id = ? AND e.type = 1 " +
                "ORDER BY e.create_time DESC";
        
        return jdbcTemplate.query(sql, new Object[]{studentId}, (rs, rowNum) -> {
            EvaluationDTO dto = new EvaluationDTO();
            dto.setId(rs.getLong("id"));
            dto.setType(rs.getInt("type"));
            dto.setScore(rs.getInt("score"));
            dto.setContent(rs.getString("content"));
            dto.setEvaluatorId(rs.getLong("evaluator_id"));
            dto.setEvaluatorName(rs.getString("evaluatorName"));
            dto.setEvaluatedId(rs.getLong("evaluated_id"));
            dto.setProjectId(rs.getLong("project_id"));
            dto.setProjectName(rs.getString("projectName"));
            dto.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
            return dto;
        });
    }

    @Override
    public List<EvaluationDTO> getEvaluationsByEnterpriseId(Long enterpriseId) {
        String sql = "SELECT e.id, e.type, e.score, e.content, e.evaluator_id, e.evaluated_id, e.project_id, e.create_time, " +
                "s.name as evaluatorName, p.title as projectName " +
                "FROM evaluation e " +
                "LEFT JOIN student s ON e.evaluator_id = s.id " +
                "LEFT JOIN project p ON e.project_id = p.id " +
                "WHERE e.evaluated_id = ? AND e.type = 2 " +
                "ORDER BY e.create_time DESC";
        
        return jdbcTemplate.query(sql, new Object[]{enterpriseId}, (rs, rowNum) -> {
            EvaluationDTO dto = new EvaluationDTO();
            dto.setId(rs.getLong("id"));
            dto.setType(rs.getInt("type"));
            dto.setScore(rs.getInt("score"));
            dto.setContent(rs.getString("content"));
            dto.setEvaluatorId(rs.getLong("evaluator_id"));
            dto.setEvaluatorName(rs.getString("evaluatorName"));
            dto.setEvaluatedId(rs.getLong("evaluated_id"));
            dto.setProjectId(rs.getLong("project_id"));
            dto.setProjectName(rs.getString("projectName"));
            dto.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
            return dto;
        });
    }
}
package com.hnkj.campuspracticesystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hnkj.campuspracticesystem.entity.Project;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Param;


public interface ProjectMapper extends BaseMapper<Project> {

    /**
     * 原子性增加当前报名人数
     * 返回受影响的行数
     */
    @Update("UPDATE t_project SET current_students = current_students + 1 " +
            "WHERE id = #{projectId} AND current_students < max_students AND is_deleted = 0")
    int updateStudentCount(@Param("projectId") Long projectId);
}

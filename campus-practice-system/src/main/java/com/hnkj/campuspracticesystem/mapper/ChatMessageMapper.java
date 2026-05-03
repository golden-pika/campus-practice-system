package com.hnkj.campuspracticesystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hnkj.campuspracticesystem.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
    
    List<ChatMessage> findByProjectAndStudent(Long projectId, Long studentId);
}

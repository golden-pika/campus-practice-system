package com.hnkj.campuspracticesystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hnkj.campuspracticesystem.entity.ChatMessage;
import com.hnkj.campuspracticesystem.mapper.ChatMessageMapper;
import com.hnkj.campuspracticesystem.service.ChatMessageService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatMessageServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage> implements ChatMessageService {

    @Override
    public List<ChatMessage> getMessagesByProjectAndStudent(Long projectId, Long studentId) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getProjectId, projectId)
                .eq(ChatMessage::getStudentId, studentId)
                .orderByAsc(ChatMessage::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public ChatMessage saveMessage(ChatMessage message) {
        message.setCreateTime(LocalDateTime.now());
        baseMapper.insert(message);
        return message;
    }
}

package com.hnkj.campuspracticesystem.service;

import com.hnkj.campuspracticesystem.entity.ChatMessage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ChatMessageService extends IService<ChatMessage> {
    
    List<ChatMessage> getMessagesByProjectAndStudent(Long projectId, Long studentId);
    
    ChatMessage saveMessage(ChatMessage message);
}

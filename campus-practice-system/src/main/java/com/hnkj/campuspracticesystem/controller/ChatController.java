package com.hnkj.campuspracticesystem.controller;

import com.hnkj.campuspracticesystem.entity.ChatMessage;
import com.hnkj.campuspracticesystem.service.ChatMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private ChatMessageService chatMessageService;

    @GetMapping("/messages")
    public Map<String, Object> getMessages(
            @RequestParam Long projectId,
            @RequestParam Long studentId
    ) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ChatMessage> messages = chatMessageService.getMessagesByProjectAndStudent(projectId, studentId);
            List<Map<String, Object>> messageList = new ArrayList<>();
            
            for (ChatMessage message : messages) {
                Map<String, Object> msg = new HashMap<>();
                msg.put("type", message.getSenderType());
                msg.put("content", message.getContent());
                msg.put("time", message.getCreateTime().toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")));
                messageList.add(msg);
            }
            
            result.put("code", 200);
            result.put("data", messageList);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取消息失败");
        }
        return result;
    }

    @PostMapping("/send")
    public Map<String, Object> sendMessage(@RequestBody ChatMessage message) {
        Map<String, Object> result = new HashMap<>();
        try {
            chatMessageService.saveMessage(message);
            result.put("code", 200);
            result.put("msg", "发送成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "发送失败");
        }
        return result;
    }
}

package com.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.entity.Message;
import com.exam.mapper.MessageMapper;
import com.exam.security.SecurityUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageService {
    private final MessageMapper messageMapper;

    public MessageService(MessageMapper messageMapper) {
        this.messageMapper = messageMapper;
    }

    public void send(Long userId, String title, String content) {
        Message message = new Message();
        message.setUserId(userId);
        message.setTitle(title);
        message.setContent(content);
        message.setReadFlag(0);
        messageMapper.insert(message);
    }

    public List<Message> myMessages() {
        Long userId = SecurityUtils.currentUser().getId();
        return messageMapper.selectList(new LambdaQueryWrapper<Message>()
                .eq(Message::getUserId, userId)
                .orderByDesc(Message::getCreatedAt));
    }

    public void markRead(Long id) {
        Long userId = SecurityUtils.currentUser().getId();
        Message message = messageMapper.selectById(id);
        if (message != null && message.getUserId().equals(userId)) {
            message.setReadFlag(1);
            messageMapper.updateById(message);
        }
    }
}

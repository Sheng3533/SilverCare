package com.example.silvercareapi.service;

import com.example.silvercareapi.dto.MessageRequest;
import com.example.silvercareapi.entity.Message;
import com.example.silvercareapi.repository.MessageRepository;
import com.example.silvercareapi.utils.CurrentUserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MessageService {

    private final MessageRepository messageRepository;

    public MessageService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    public List<Message> getMessages() {
        Long userId = CurrentUserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        return messageRepository.findByFromUserIdOrToUserIdOrderByCreatedAtDesc(userId, userId);
    }

    @Transactional
    public Message sendMessage(MessageRequest request) {
        Long fromUserId = CurrentUserContext.getUserId();
        if (fromUserId == null) {
            throw new RuntimeException("未登录");
        }
        Message message = new Message();
        message.setFromUserId(fromUserId);
        message.setToUserId(request.getToUserId());
        message.setContent(request.getContent());
        message.setType(Message.MessageType.valueOf(request.getType().toUpperCase()));
        return messageRepository.save(message);
    }

    @Transactional
    public Message markRead(Long id) {
        Message message = messageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("消息不存在"));
        message.setIsRead(true);
        return messageRepository.save(message);
    }
}

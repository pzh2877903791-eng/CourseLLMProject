package com.example.coursellm.service;

import com.example.coursellm.domain.Conversation;
import com.example.coursellm.domain.Course;
import com.example.coursellm.domain.Message;
import com.example.coursellm.domain.MessageRole;
import com.example.coursellm.domain.UserAccount;
import com.example.coursellm.repository.ConversationRepository;
import com.example.coursellm.repository.MessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final LlmService llmService;

    public ConversationService(ConversationRepository conversationRepository, MessageRepository messageRepository, LlmService llmService) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.llmService = llmService;
    }

    @Transactional
    public Conversation startConversation(UserAccount user, Course course, String title) {
        Conversation c = new Conversation();
        c.setUser(user);
        c.setCourse(course);
        c.setTitle(title);
        return conversationRepository.save(c);
    }

    @Transactional(readOnly = true)
    public List<Conversation> listRecent(UserAccount user) {
        return conversationRepository.findTop10ByUserOrderByCreatedAtDesc(user);
    }

    @Transactional
    public String sendUserMessage(Conversation conversation, String systemPrompt, String userInput) {
        Message userMsg = new Message();
        userMsg.setConversation(conversation);
        userMsg.setRole(MessageRole.USER);
        userMsg.setContent(userInput);
        messageRepository.save(userMsg);

        String assistant = llmService.generateAssistantReply(systemPrompt, conversation.getMessages(), userInput);

        Message assistantMsg = new Message();
        assistantMsg.setConversation(conversation);
        assistantMsg.setRole(MessageRole.ASSISTANT);
        assistantMsg.setContent(assistant);
        messageRepository.save(assistantMsg);
        return assistant;
    }
}



package com.example.coursellm.repository;

import com.example.coursellm.domain.Conversation;
import com.example.coursellm.domain.Course;
import com.example.coursellm.domain.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    List<Conversation> findTop10ByUserOrderByCreatedAtDesc(UserAccount user);
    List<Conversation> findByUserAndCourseOrderByCreatedAtDesc(UserAccount user, Course course);
}



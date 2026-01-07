package com.example.coursellm.repository;

import com.example.coursellm.domain.Course;
import com.example.coursellm.domain.PromptScope;
import com.example.coursellm.domain.PromptTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PromptTemplateRepository extends JpaRepository<PromptTemplate, Long> {
    List<PromptTemplate> findByScope(PromptScope scope);
    List<PromptTemplate> findByScopeAndCourse(PromptScope scope, Course course);
}



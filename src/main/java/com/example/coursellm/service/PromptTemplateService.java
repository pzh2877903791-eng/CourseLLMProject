package com.example.coursellm.service;

import com.example.coursellm.domain.Course;
import com.example.coursellm.domain.PromptScope;
import com.example.coursellm.domain.PromptTemplate;
import com.example.coursellm.repository.PromptTemplateRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PromptTemplateService {

    private final PromptTemplateRepository templateRepository;

    public PromptTemplateService(PromptTemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    public List<PromptTemplate> listGlobalTemplates() {
        return templateRepository.findByScope(PromptScope.GLOBAL);
    }

    public List<PromptTemplate> listCourseTemplates(Course course) {
        return templateRepository.findByScopeAndCourse(PromptScope.COURSE, course);
    }

    public Map<String, String> parseVariablesCsv(String csv) {
        Map<String, String> map = new HashMap<>();
        if (!StringUtils.hasText(csv)) {
            return map;
        }
        for (String key : csv.split(",")) {
            String k = key.trim();
            if (!k.isEmpty()) {
                map.put(k, "");
            }
        }
        return map;
    }

    public String renderTemplate(String template, Map<String, String> variables) {
        if (template == null) return "";
        String result = template;
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            String placeholder = "{{" + entry.getKey() + "}}";
            result = result.replace(placeholder, entry.getValue() == null ? "" : entry.getValue());
        }
        return result;
    }

    public String buildSystemPromptForCourse(Course course, Map<String, String> variables) {
        List<PromptTemplate> templates = listGlobalTemplates();
        templates.addAll(listCourseTemplates(course));
        String joined = templates.stream()
            .map(t -> renderTemplate(t.getSystemPrompt(), variables))
            .collect(Collectors.joining("\n\n"));
        return joined;
    }
}



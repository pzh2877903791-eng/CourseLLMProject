package com.example.coursellm.web;

import com.example.coursellm.domain.PromptScope;
import com.example.coursellm.domain.PromptTemplate;
import com.example.coursellm.repository.PromptTemplateRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AdminPromptController {
    private final PromptTemplateRepository promptTemplateRepository;

    public AdminPromptController(PromptTemplateRepository promptTemplateRepository) {
        this.promptTemplateRepository = promptTemplateRepository;
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/admin/prompts")
    public String list(Model model) {
        model.addAttribute("prompts", promptTemplateRepository.findAll());
        model.addAttribute("newPrompt", new PromptTemplate());
        model.addAttribute("scopes", PromptScope.values());
        return "admin_prompts";
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping("/admin/prompts")
    public String create(@ModelAttribute("newPrompt") PromptTemplate pt) {
        if (pt.getScope() == null) {
            pt.setScope(PromptScope.GLOBAL);
        }
        promptTemplateRepository.save(pt);
        return "redirect:/admin/prompts";
    }
}



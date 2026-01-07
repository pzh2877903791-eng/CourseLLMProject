package com.example.coursellm.web;

import com.example.coursellm.domain.UserAccount;
import com.example.coursellm.repository.ConversationRepository;
import com.example.coursellm.repository.CourseRepository;
import com.example.coursellm.repository.UserAccountRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final CourseRepository courseRepository;
    private final ConversationRepository conversationRepository;
    private final UserAccountRepository userAccountRepository;

    public HomeController(CourseRepository courseRepository, ConversationRepository conversationRepository, UserAccountRepository userAccountRepository) {
        this.courseRepository = courseRepository;
        this.conversationRepository = conversationRepository;
        this.userAccountRepository = userAccountRepository;
    }

    @GetMapping("/")
    public String index(@AuthenticationPrincipal User principal, Model model) {
        UserAccount ua = userAccountRepository.findByUsername(principal.getUsername()).orElseThrow();
        model.addAttribute("courses", courseRepository.findAll());
        model.addAttribute("recentConversations", conversationRepository.findTop10ByUserOrderByCreatedAtDesc(ua));
        model.addAttribute("username", ua.getUsername());
        return "index";
    }
}



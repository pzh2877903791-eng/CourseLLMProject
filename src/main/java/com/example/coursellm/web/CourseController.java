package com.example.coursellm.web;

import com.example.coursellm.domain.Conversation;
import com.example.coursellm.domain.Course;
import com.example.coursellm.domain.UserAccount;
import com.example.coursellm.repository.ConversationRepository;
import com.example.coursellm.repository.CourseRepository;
import com.example.coursellm.repository.UserAccountRepository;
import com.example.coursellm.service.ConversationService;
import com.example.coursellm.service.PromptTemplateService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
public class CourseController {
    private final CourseRepository courseRepository;
    private final ConversationRepository conversationRepository;
    private final UserAccountRepository userAccountRepository;
    private final ConversationService conversationService;
    private final PromptTemplateService promptTemplateService;

    public CourseController(CourseRepository courseRepository, ConversationRepository conversationRepository, UserAccountRepository userAccountRepository, ConversationService conversationService, PromptTemplateService promptTemplateService) {
        this.courseRepository = courseRepository;
        this.conversationRepository = conversationRepository;
        this.userAccountRepository = userAccountRepository;
        this.conversationService = conversationService;
        this.promptTemplateService = promptTemplateService;
    }

    @GetMapping("/courses/{courseId}")
    public String viewCourse(@PathVariable Long courseId,
                             @AuthenticationPrincipal User principal,
                             Model model) {
        Course course = courseRepository.findById(courseId).orElseThrow();
        UserAccount ua = userAccountRepository.findByUsername(principal.getUsername()).orElseThrow();

        Conversation conversation = conversationRepository.findByUserAndCourseOrderByCreatedAtDesc(ua, course)
            .stream().findFirst()
            .orElseGet(() -> conversationService.startConversation(ua, course, course.getName() + " 对话"));

        model.addAttribute("course", course);
        model.addAttribute("conversation", conversation);
        model.addAttribute("messages", conversation.getMessages());
        return "course_chat";
    }

    @PostMapping("/courses/{courseId}/send")
    public String sendMessage(@PathVariable Long courseId,
                              @AuthenticationPrincipal User principal,
                              @RequestParam("userInput") String userInput,
                              RedirectAttributes ra) {
        Course course = courseRepository.findById(courseId).orElseThrow();
        UserAccount ua = userAccountRepository.findByUsername(principal.getUsername()).orElseThrow();
        Conversation conversation = conversationRepository.findByUserAndCourseOrderByCreatedAtDesc(ua, course)
            .stream().findFirst()
            .orElseGet(() -> conversationService.startConversation(ua, course, course.getName() + " 对话"));

        Map<String, String> vars = new HashMap<>();
        vars.put("courseName", course.getName());
        vars.put("courseCode", course.getCode());
        String systemPrompt = promptTemplateService.buildSystemPromptForCourse(course, vars);
        conversationService.sendUserMessage(conversation, systemPrompt, userInput);
        ra.addFlashAttribute("sent", true);
        return "redirect:/courses/" + courseId;
    }
}



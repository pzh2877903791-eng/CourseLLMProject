package com.example.coursellm.config;

import com.example.coursellm.domain.Course;
import com.example.coursellm.domain.PromptScope;
import com.example.coursellm.domain.PromptTemplate;
import com.example.coursellm.domain.UserAccount;
import com.example.coursellm.repository.CourseRepository;
import com.example.coursellm.repository.PromptTemplateRepository;
import com.example.coursellm.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(UserAccountRepository users, CourseRepository courses,
                               PromptTemplateRepository prompts, PasswordEncoder encoder) {
        return args -> {
            if (users.findByUsername("admin").isEmpty()) {
                UserAccount admin = new UserAccount();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("admin123"));
                admin.setRoles("ROLE_ADMIN,ROLE_USER");
                admin.setEnabled(true);
                users.save(admin);
            }
            if (users.findByUsername("student").isEmpty()) {
                UserAccount student = new UserAccount();
                student.setUsername("student");
                student.setPassword(encoder.encode("student123"));
                student.setRoles("ROLE_USER");
                student.setEnabled(true);
                users.save(student);
            }
            if (courses.count() == 0) {
                Course c1 = new Course();
                c1.setCode("CS101");
                c1.setName("计算机基础");
                c1.setDescription("涵盖计算机系统、数据结构与算法的基础内容。");
                courses.save(c1);

                Course c2 = new Course();
                c2.setCode("SE201");
                c2.setName("软件工程");
                c2.setDescription("介绍软件需求、设计、测试与工程实践。");
                courses.save(c2);
            }
            if (prompts.count() == 0) {
                PromptTemplate pt = new PromptTemplate();
                pt.setName("默认助教角色");
                pt.setScope(PromptScope.GLOBAL);
                pt.setVariablesCsv("courseName,courseCode");
                pt.setSystemPrompt("""
你是高校课程《{{courseName}}》的智能助教。请遵循以下原则回答学生问题：
1) 使用简洁、结构化的中文表达，适当给出步骤、示例或代码片段；
2) 若问题与课程无关，礼貌提示并引导回课程主题；
3) 遇到含糊问题时，先澄清再作答；
4) 遵循诚信与学术规范，禁止提供直接抄袭的作业答案；
5) 如需外部知识，给出简要背景并标注假设。
""");
                prompts.save(pt);
            }
        };
    }
}



package com.project;

import com.project.service.LLMService;

public class LLMServiceTest {
    public static void main(String[] args) {
        // 1️⃣ 创建 LLMService 对象
        LLMService llm = new LLMService();

        // 2️⃣ 调用 queryLLM 方法
        String result = llm.queryLLM("测试一下 LLMService");
        System.out.println(result);

        // 3️⃣ 测试上下文功能（可选）
        llm.setContext("user1", "这是上一次对话内容");
        System.out.println("User1 上下文: " + llm.getContext("user1"));
    }
}

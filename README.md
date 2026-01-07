## 基于大语言模型的课程智能答疑与学习辅助系统（Spring Boot + Thymeleaf）

### 功能概览
- 用户登录（JPA + Spring Security 表单登录）
- 课程管理（示例数据）
- Prompt 模板管理（全局 / 课程作用域，变量替换）
- 会话与消息记录（课程上下文对话）
- LLM 调用（OpenAI Chat Completions，可在无 Key 时自动使用模拟回复）

### 本地运行
1. 安装 Java 17 和 Maven
2. 设置环境变量（可选）：
   - Windows PowerShell 示例：
     ```powershell
     $env:OPENAI_API_KEY="sk-xxxx"
     ```
   - 未设置 `OPENAI_API_KEY` 时，将使用模拟回复（可在 `application.properties` 中通过 `llm.mockWhenNoKey` 控制）
3. 启动应用：
   ```bash
   mvn spring-boot:run
   ```
4. 访问：
   - 应用：`http://localhost:8080`
   - H2 控制台：`http://localhost:8080/h2-console`（JDBC URL: `jdbc:h2:mem:coursellm`）

### 账号信息（示例数据）
- 管理员：`admin / admin123`
- 学生：`student / student123`

### 主要入口
- 控制台（课程与最近会话）：`/`
- 课程对话页：`/courses/{courseId}`
- Prompt 管理（管理员）：`/admin/prompts`

### LLM 配置
- `application.properties` 中的关键配置：
  - `llm.provider=openai`
  - `llm.openai.model=gpt-4o-mini`
  - `llm.openai.apiKey=${OPENAI_API_KEY:}`
  - `llm.mockWhenNoKey=true`

### 说明
- 数据库使用内存 H2，并在启动时通过 `CommandLineRunner` 注入示例用户、课程与默认 Prompt。
- 若后续需要切换 MySQL，请在 `application.properties` 中配置对应 DataSource 并将 `spring.jpa.hibernate.ddl-auto` 调整为合适的策略。



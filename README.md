\# CourseLLMProject



>  课程智能答疑与学习辅助系统（Java + Spring Boot + Thymeleaf + LLM）



\## 一、项目简介



本项目是一个基于 \*\*Java 全栈\*\* 的课程智能答疑系统，前端使用 \*\*Thymeleaf\*\* 渲染页面，后端使用 \*\*Spring Boot\*\* 管理业务逻辑，数据库使用 \*\*MySQL\*\* 持久化存储用户数据、课程信息、Prompt、聊天记录和调用日志。  



系统通过封装的 \*\*LLMService\*\* 调用外部大语言模型，实现智能问答功能。 



\## 二、技术栈



\- \*\*前端\*\*：Thymeleaf + HTML + CSS  

\- \*\*后端\*\*：Spring Boot  

\- \*\*数据库\*\*：MySQL + Spring Data JPA  

\- \*\*LLM 调用\*\*：HTTP API  

\- \*\*构建工具\*\*：Maven  



\## 三、文件夹结构与分工



CourseLLMProject/

├── src/

│ ├── main/java/com/project/

│ │ ├── controller/ ← C 负责前端接口和页面交互

│ │ ├── service/ ← 我负责 LLMService 和业务逻辑

│ │ ├── dao/ ← B 负责数据库访问接口

│ │ └── model/ ← 实体类（数据库表对应，团队共享）

│ ├── main/resources/

│ │ ├── templates/ ← C 负责 Thymeleaf 页面

│ │ ├── static/ ← C 负责静态资源 (CSS/JS/图片)

│ │ └── application.properties ← 数据库和 LLM API 配置

│ └── test/ ← D 负责测试代码

├── pom.xml ← Maven 配置文件

└── README.md ← 项目说明文档



\- \*\*潘展鸿\*\*：Service 层（LLMService）、架构设计、文档、答辩  

\- \*\*王劲松\*\*：DAO 层、数据库访问、数据接口  

\- \*\*王胤凯\*\*：Controller + 前端页面、页面渲染与交互  

\- \*\*莫朕煜\*\*：测试用例、文档辅助、PPT制作、答辩辅助  



\## 四、快速启动指南



1\. \*\*克隆或下载项目\*\*



```bash

git clone <仓库地址>

cd CourseLLMProject

```

2\. \*\*配置数据库\*\*



* 在 MySQL 中创建数据库 course\_llm\_db



* 修改 src/main/resources/application.properties：



```properties

复制代码

spring.datasource.url=jdbc:mysql://localhost:3306/course\_llm\_db?useSSL=false\&serverTimezone=UTC

spring.datasource.username=root

spring.datasource.password=你的数据库密码

spring.jpa.hibernate.ddl-auto=update

```

3\. \*\*配置 LLM API Key\*\*



* 在 application.properties 或 LLMService.java 中添加你的 API Key：



```properties

复制代码

llm.api.key=你的API\_KEY

llm.api.url=https://api.example.com/v1/llm

```

4\. \*\*编译与运行\*\*



```bash

复制代码

mvn clean install

mvn spring-boot:run

```

5\. \*\*访问系统\*\*



* 打开浏览器访问：http://localhost:8080/



* 进入登录页 → 选择课程 → 提问 → 查看 LLM 回答



\## 五、注意事项



* 每个组员只修改自己负责的模块，避免冲突：

&nbsp;	\* Service 层 → 你负责	

&nbsp;	\* DAO 层 → B

&nbsp;	\* Controller + templates → C

&nbsp;	\* Test + 文档 → D

* LLM 调用接口封装在 LLMService.java，不要直接在 Controller 调用外部 API
* 所有数据库操作通过 DAO 层完成，Service 层只负责业务逻辑








# Emotional-Agent - AI 智能体应用平台

<div align="center">

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.4-brightgreen)
![Spring AI](https://img.shields.io/badge/Spring%20AI-1.0.0-blue)
![Vue](https://img.shields.io/badge/Vue-3.2-brightgreen)
![License](https://img.shields.io/badge/License-MIT-yellow)

**基于 Spring AI 构建的全栈 AI 智能体应用，支持 RAG、工具调用、MCP 协议和用户记忆系统**

</div>

---

## 📋 项目简介

Emotional-Agent 是一个功能强大的 AI 智能体应用平台，集成了多种先进的 AI 技术：

- **🤖 智能对话系统**：支持多轮对话、上下文记忆
- **📚 RAG 知识库问答**：基于向量检索的增强生成
- **🛠️ 工具调用能力**：9+ 内置工具，支持自主规划执行
- **🔌 MCP 协议支持**：可扩展的外部服务集成
- **💾 用户记忆系统**：智能偏好提取与置信度评分
- **📊 结构化输出**：自动生成恋爱报告等结构化数据

### 核心应用场景

1. **AI 恋爱大师（LoveApp）**：专业的情感顾问，提供个性化恋爱建议
2. **超级智能体（YuManus）**：全能型 AI 助手，自主规划完成复杂任务

---

## ✨ 核心功能

### 1. AI 恋爱大师（LoveApp）

#### 基础功能
- ✅ 多轮对话记忆（支持会话隔离）
- ✅ 流式响应（SSE）
- ✅ 角色扮演（恋爱心理专家）
- ✅ 三种情感状态引导（单身/恋爱/已婚）

#### 高级功能
- 🎯 **RAG 知识库问答**
  - 加载 Markdown 文档（单身篇、恋爱篇、已婚篇）
  - 查询重写优化检索效果
  - 向量相似度检索（支持 PgVector / 云向量库）
  - 上下文增强生成

- 📝 **结构化输出**
  - 自动生成恋爱报告
  - JSON 格式输出（标题 + 建议列表）
  - 类型安全的实体映射

- 🔧 **工具调用**
  - 网络搜索（WebSearchTool）
  - 网页抓取（WebScrapingTool）
  - 文件操作（FileOperationTool）
  - PDF 生成（PDFGenerationTool）
  - 资源下载（ResourceDownloadTool）
  - 终端命令（TerminalOperationTool）

- 🔌 **MCP 服务集成**
  - 支持 SSE/STDIO 协议
  - 动态加载外部工具
  - 图像搜索扩展（yu-image-search-mcp-server）

### 2. 超级智能体（YuManus）

#### 核心特性
- 🧠 **自主规划能力**：根据任务动态选择工具组合
- 🔄 **多步推理执行**：最多 20 步迭代完成任务
- 🛠️ **丰富工具生态**：9+ 内置工具随时调用
- 📊 **实时进度反馈**：每步执行结果清晰展示
- ⏹️ **智能终止机制**：任务完成自动结束

#### 工作流程
```
用户请求 → 思考分析 → 选择工具 → 执行工具 → 观察结果
   ↑                                              ↓
   └──────────── 判断是否完成 ←───────────────────┘
```

### 3. 用户记忆系统

#### 短期记忆
- 💬 对话历史保留（MessageWindowChatMemory）
- 📁 文件持久化存储（FileBasedChatMemory）
- 🔢 可配置消息窗口大小

#### 长期记忆（用户画像）
- 👤 **用户偏好存储**
  - 情感状态（单身/恋爱/已婚）
  - 兴趣爱好列表
  - 沟通风格（直接/温和/分析/情感型）
  - 历史问题记录
  - 个性化偏好设置

- 🎯 **智能置信度评分**
  - 多维度评估（频率/时效/情感/来源/一致性）
  - 动态等级划分（HIGH/MEDIUM/LOW）
  - 矛盾检测与处理
  - 时间衰减机制

- 📈 **交互历史追踪**
  - 话题提取与分类
  - 情感倾向分析
  - 最近交互摘要
  - 偏好演变记录

---

## 🏗️ 技术架构

### 后端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 21 | 运行时环境 |
| Spring Boot | 3.4.4 | Web 框架 |
| Spring AI | 1.0.0 | AI 集成框架 |
| Spring AI Alibaba | 1.0.0.2 | 阿里云百炼集成 |
| DashScope SDK | 2.19.1 | 通义千问 API |
| Ollama | - | 本地模型支持 |
| PostgreSQL + PgVector | - | 向量数据库 |
| LangChain4J | 1.0.0-beta2 | AI 工具库 |
| Kryo | 5.6.2 | 序列化库 |
| Jsoup | 1.19.1 | HTML 解析 |
| iText PDF | 9.1.0 | PDF 生成 |
| Hutool | 5.8.37 | Java 工具类 |
| Knife4j | 4.4.0 | API 文档 |

### 前端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.2.47 | 前端框架 |
| Vue Router | 4.1.6 | 路由管理 |
| Axios | 1.3.6 | HTTP 客户端 |
| Vite | 4.3.9 | 构建工具 |
| @vueuse/head | 2.0.0 | Head 管理 |

### 架构设计

```
┌─────────────────────────────────────────────────────────┐
│                     前端层 (Vue3)                        │
│  ┌──────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │  Home    │  │ LoveMaster   │  │  SuperAgent      │  │
│  └──────────┘  └──────────────┘  └──────────────────┘  │
└──────────────────────┬──────────────────────────────────┘
                       │ HTTP/SSE
┌──────────────────────▼──────────────────────────────────┐
│                  后端层 (Spring Boot)                     │
│  ┌──────────────────────────────────────────────────┐  │
│  │           Controller 层                           │  │
│  │  AiController / HealthController                 │  │
│  └──────────────────────┬───────────────────────────┘  │
│                         │                               │
│  ┌──────────────────────▼───────────────────────────┐  │
│  │           Service 层                              │  │
│  │  ┌─────────────┐  ┌──────────────────────────┐  │  │
│  │  │  LoveApp    │  │       Manus              │  │  │
│  │  └─────────────┘  └──────────────────────────┘  │  │
│  └──────────────────────┬───────────────────────────┘  │
│                         │                               │
│  ┌──────────────────────▼───────────────────────────┐  │
│  │           AI 层 (Spring AI)                       │  │
│  │  ┌──────────┐  ┌────────┐  ┌─────────────────┐  │  │
│  │  │ChatClient│  │Advisor │  │  ToolCallback   │  │  │
│  │  └──────────┘  └────────┘  └─────────────────┘  │  │
│  └──────────────────────┬───────────────────────────┘  │
│                         │                               │
│  ┌──────────────────────▼───────────────────────────┐  │
│  │           增强层                                  │  │
│  │  ┌──────┐  ┌──────┐  ┌──────┐  ┌─────────────┐  │  │
│  │  │ RAG  │  │Tools │  │ MCP  │  │ ChatMemory  │  │  │
│  │  └──────┘  └──────┘  └──────┘  └─────────────┘  │  │
│  └──────────────────────────────────────────────────┘  │
└──────────────────────┬──────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────┐
│                  外部服务层                               │
│  ┌──────────────┐  ┌──────────┐  ┌──────────────────┐  │
│  │ DashScope    │  │  Ollama  │  │  PostgreSQL      │  │
│  │ (通义千问)    │  │ (本地模型)│  │  + PgVector      │  │
│  └──────────────┘  └──────────┘  └──────────────────┘  │
│  ┌──────────────┐  ┌────────────────────────────────┐  │
│  │ MCP Servers  │  │  External APIs (Search, etc.)  │  │
│  └──────────────┘  └────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

---

## 🚀 快速开始

### 环境要求

- **JDK**: 21+
- **Maven**: 3.9+
- **Node.js**: 16+
- **PostgreSQL**: 14+（可选，用于 PgVector）
- **Ollama**: （可选，用于本地模型）

### 1. 后端启动

#### 步骤 1：配置 API Key

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  ai:
    dashscope:
      api-key: your-api-key  # 替换为你的阿里云 DashScope API Key
      chat:
        options:
          model: qwen-plus

search-api:
  api-key: 你的 API Key  # 替换为搜索 API Key
```

#### 步骤 2：（可选）配置 PgVector

如果需要向量检索功能，取消注释并配置：

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/your_database
    username: root
    password: 123456
  ai:
    vectorstore:
      pgvector:
        index-type: HNSW
        dimensions: 1536
        distance-type: COSINE_DISTANCE
```

#### 步骤 3：（可选）配置 MCP 服务

```yaml
spring:
  ai:
    mcp:
      client:
        sse:
          connections:
            server1:
              url: http://localhost:8127
        stdio:
          servers-configuration: classpath:mcp-servers.json
```

#### 步骤 4：启动后端

```bash
# 方式：使用 Maven
mvn spring-boot:run
```

后端服务将在 `http://localhost:8123/api` 启动

访问 API 文档：`http://localhost:8123/api/doc.html`

### 2. 前端启动

```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build
```

前端服务将在 `http://localhost:5173` 启动

### 3. （可选）启动 MCP 服务

```bash

mvn spring-boot:run
```

---

## 📡 API 接口

### AI 恋爱大师接口

#### 1. 同步对话
```http
GET /api/ai/love_app/chat/sync?message=你好&chatId=user123
```

**响应**：
```json
"你好！我是恋爱心理专家，很高兴为你提供帮助..."
```

#### 2. SSE 流式对话
```http
GET /api/ai/love_app/chat/sse?message=你好&chatId=user123
```

**响应**：
```
data: 你好

data: ！

data: 我是...
```

#### 3. Server-Sent Event 格式
```http
GET /api/ai/love_app/chat/server_sent_event?message=你好&chatId=user123
```

#### 4. SseEmitter 格式
```http
GET /api/ai/love_app/chat/sse_emitter?message=你好&chatId=user123
```

### 超级智能体接口

#### 流式对话
```http
GET /api/ai/manus/chat?message=帮我搜索最新的AI新闻
```

**响应**：流式返回智能体的思考和执行过程

### 健康检查
```http
GET /api/health
```

**响应**：
```json
{
  "status": "UP",
  "timestamp": "2026-04-26T20:30:00"
}
```

---

## 🎯 使用示例

### 示例 1：AI 恋爱大师基础对话

```javascript
// 前端调用
const response = await fetch(
  'http://localhost:8123/api/ai/love_app/chat/sse?message=如何处理异地恋？&chatId=user123'
);

const reader = response.body.getReader();
while (true) {
  const { done, value } = await reader.read();
  if (done) break;
  const chunk = new TextDecoder().decode(value);
  console.log(chunk); // 流式输出
}
```

### 示例 2：RAG 知识库问答

```java
// 后端调用
@Autowired
private LoveApp loveApp;

String answer = loveApp.doChatWithRag("如何改善沟通？", "user123");
// 自动从恋爱知识库中检索相关内容并生成回答
```

### 示例 3：超级智能体执行任务

```java
// YuManus 自主规划执行
YuManus yuManus = new YuManus(allTools, dashscopeChatModel);
SseEmitter emitter = yuManus.runStream("帮我搜索北京明天的天气，并生成PDF报告");

// 智能体将自动：
// 1. 搜索天气信息
// 2. 获取详细数据
// 3. 生成 PDF 报告
// 4. 返回文件路径
```

### 示例 4：生成恋爱报告

```java
LoveApp.LoveReport report = loveApp.doChatWithReport("我和男朋友经常吵架", "user123");

System.out.println(report.title()); 
// "user123的恋爱报告"

System.out.println(report.suggestions());
// ["建议1: ...", "建议2: ..."]
```

---

## 🔧 核心模块详解

### 1. Advisor 增强器

#### MyLoggerAdvisor
记录 AI 调用的完整日志，便于调试和观察。

```java
ChatClient chatClient = ChatClient.builder(dashscopeChatModel)
    .defaultAdvisors(new MyLoggerAdvisor())
    .build();
```

#### ReReadingAdvisor
通过重新阅读上下文增强推理能力。

### 2. RAG 检索增强

#### 文档加载
```java
// 自动加载 Markdown 文档
LoveAppDocumentLoader loader = new LoveAppDocumentLoader();
List<Document> documents = loader.loadDocuments();
```

#### 查询重写
```java
// 优化用户查询
QueryRewriter rewriter = new QueryRewriter();
String rewrittenQuery = rewriter.doQueryRewrite("怎么谈恋爱");
// → "恋爱技巧 约会方法 关系建立"
```

#### 向量检索
```java
// 使用 PgVector 进行相似度搜索
VectorStore vectorStore = new PgVectorVectorStore(...);
List<Document> results = vectorStore.similaritySearch(query);
```

### 3. 工具调用

#### 工具注册
```java
@Configuration
public class ToolRegistration {
    @Bean
    public ToolCallback[] allTools() {
        return new ToolCallback[] {
            new WebSearchTool(),
            new FileOperationTool(),
            new PDFGenerationTool(),
            // ... 更多工具
        };
    }
}
```

#### 工具使用
```java
chatClient.prompt()
    .user("搜索最新的AI新闻")
    .toolCallbacks(allTools)
    .call()
    .chatResponse();
// AI 自动决定调用 WebSearchTool
```

### 4. 对话记忆

#### 基于内存
```java
MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
    .chatMemoryRepository(new InMemoryChatMemoryRepository())
    .maxMessages(20)
    .build();
```

#### 基于文件
```java
String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
ChatMemory chatMemory = new FileBasedChatMemory(fileDir);
```

---

## 📊 用户记忆系统流程

### 偏好提取流程

```
用户发送消息
    ↓
1. 加载用户画像 (getUserProfile)
    ↓
2. 生成上下文提示词 (getUserContextPrompt)
   ├─ 情感状态
   ├─ 兴趣爱好
   ├─ 沟通风格
   ├─ 历史问题
   └─ 最近交互记录
    ↓
3. AI 生成回答（包含用户上下文）
    ↓
4. 提取新偏好 (extractAndUpdatePreferences)
   ├─ AI 分析对话内容
   ├─ 提取关键信息 (JSON格式)
   │   ├─ relationshipStatus
   │   ├─ interests
   │   ├─ communicationStyle
   │   ├─ keyIssues
   │   └─ preferences
   ├─ 更新用户画像
   ├─ 添加交互记录
   └─ 保存到文件
    ↓
5. 返回响应给用户
```

### 置信度评分流程

```
用户说："我非常喜欢晚上聊天，这对我来说很重要！"
    ↓
1. ConfidenceAnalyzer.analyzeConfidence()
   ├─ 表达清晰度: 0.85 (包含"我喜欢")
   ├─ 情感强度: 0.75 (包含"非常"、"重要"、"！")
   ├─ 确定性: 0.9 (AI分析返回)
   └─ 来源类型: "explicit_statement"
    ↓
2. 创建/更新 PreferenceItem
   ├─ key: "preferredContactTime"
   ├─ value: "晚上"
   ├─ mentionCount: 1 → 2
   ├─ emotionalIntensity: 0.75
   ├─ source: "explicit_statement"
   └─ isContradicted: false
    ↓
3. 计算置信度
   ├─ 频率分: 0.25 (提及2次)
   ├─ 时效分: 0.25 (刚提到)
   ├─ 情感分: 0.75 × 0.15 = 0.1125
   ├─ 来源分: 0.25 (明确陈述)
   ├─ 一致性分: 0.10
   └─ 总置信度: 0.9625 → HIGH
    ↓
4. 保存到用户画像
    ↓
5. 下次对话时使用高置信度偏好
```

### 置信度计算公式

```
总置信度 = 频率评分 + 时效评分 + 情感评分 + 来源评分 + 一致性评分

频率评分：
  - 1次提及: 0.15
  - 2次提及: 0.25
  - 3-5次提及: 0.35
  - 5次以上: 0.45

时效评分：
  - 7天内: 0.25
  - 30天内: 0.15
  - 90天内: 0.10
  - 90天以上: 0.05

情感评分 = 情感强度 × 0.15

来源评分：
  - 明确陈述 (explicit_statement): 0.25
  - 观察发现 (observation): 0.15
  - 推理得出 (inference): 0.10

一致性评分：
  - 多次提及且无矛盾: 0.10
  - 单次提及: 0.0

矛盾惩罚：如果存在矛盾信息，总置信度 × 0.5

等级划分：
  - HIGH: ≥ 0.8
  - MEDIUM: ≥ 0.5
  - LOW: < 0.5
```

---

## 🧪 测试

### 运行单元测试

```bash
mvn test
```

### 主要测试类

- `YuManusTest.java` - 超级智能体测试
- `LoveAppTest.java` - 恋爱大师测试
- `WebSearchToolTest.java` - 搜索工具测试
- `FileOperationToolTest.java` - 文件工具测试
- `PDFGenerationToolTest.java` - PDF 生成测试

---

## 📝 开发指南

### 添加新工具

1. 创建工具类：

```java
@Component
@Description("工具描述")
public class MyCustomTool implements Function<MyCustomTool.Request, MyCustomTool.Response> {
    
    @Data
    public static class Request {
        @JsonProperty(description = "参数描述")
        private String param;
    }
    
    @Data
    public static class Response {
        private String result;
    }
    
    @Override
    public Response apply(Request request) {
        // 实现工具逻辑
        return new Response();
    }
}
```

2. 注册工具：

```java
@Bean
public ToolCallback myCustomTool(MyCustomTool tool) {
    return FunctionToolCallback.builder("myCustomTool", tool)
            .description("工具描述")
            .inputType(MyCustomTool.Request.class)
            .build();
}
```

### 添加新的 RAG 文档

1. 在 `src/main/resources/document/` 添加 Markdown 文件
2. 使用 `LoveAppDocumentLoader` 加载文档
3. 向量化并存入 VectorStore

```java
@Autowired
private LoveAppDocumentLoader documentLoader;

@Autowired
private VectorStore vectorStore;

public void loadNewDocuments() {
    List<Document> documents = documentLoader.loadDocuments();
    vectorStore.add(documents);
}
```

### 自定义 Advisor

```java
public class MyCustomAdvisor implements CallAroundAdvisor {
    
    @Override
    public String getName() {
        return "MyCustomAdvisor";
    }
    
    @Override
    public int getOrder() {
        return 0;
    }
    
    @Override
    public AdvisedResponse aroundCall(AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {
        // 前置处理
        log.info("Before call: {}", advisedRequest);
        
        // 调用下一个 Advisor
        AdvisedResponse response = chain.nextAroundCall(advisedRequest);
        
        // 后置处理
        log.info("After call: {}", response);
        
        return response;
    }
}
```

---

## 🔍 常见问题

### Q1: 如何更换 AI 模型？

修改 `application.yml`：

```yaml
spring:
  ai:
    dashscope:
      chat:
        options:
          model: qwen-max  # 改为其他模型
```

或使用 Ollama 本地模型：

```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        model: llama3
```

### Q2: 如何清空对话记忆？

删除记忆文件：

```bash
rm -rf tmp/chat-memory/*
```

或在代码中使用新的 `chatId`。

### Q3: PgVector 初始化失败？

确保 PostgreSQL 已安装 pgvector 扩展：

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

### Q4: 如何查看 AI 调用日志？

已在 `application.yml` 中配置：

```yaml
logging:
  level:
    org.springframework.ai: DEBUG
```

日志将显示完整的 AI 调用过程。

### Q5: 工具调用不生效？

检查：
1. 工具是否正确注册为 Bean
2. 是否在 ChatClient 中添加了 `.toolCallbacks()`
3. 工具描述是否清晰（影响 AI 选择）

---

## 📄 许可证

MIT License

---

## 🙏 致谢

- [Spring AI](https://spring.io/projects/spring-ai)
- [Alibaba Cloud AI](https://help.aliyun.com/product/334400.htm)
- [LangChain4J](https://docs.langchain4j.dev/)
- [Vue.js](https://vuejs.org/)
- [PgVector](https://github.com/pgvector/pgvector)

---

## 📮 联系方式

如有问题或建议，欢迎提交 Issue 或 Pull Request！

**项目地址**: [GitHub Repository](https://github.com/your-repo/yu-ai-agent)

---

<div align="center">
**⭐ 如果这个项目对你有帮助，请给个 Star！**

</div>

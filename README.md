# YuAI 🚀

<div align="center">

![Java](https://img.shields.io/badge/Java-21-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.6-brightgreen.svg)
![Vue](https://img.shields.io/badge/Vue-3.5.18-4FC08D.svg)
![License](https://img.shields.io/badge/License-MIT-blue.svg)

**基于 AI 驱动的智能代码生成平台**

[功能特性](#功能特性) • [技术架构](#技术架构) • [快速开始](#快速开始) • [项目结构](#项目结构) • [部署指南](#部署指南)

</div>

---

## 📖 项目简介

YuAI Code Mother 是一个基于 AI 大模型的智能代码生成平台，通过集成 LangChain4j 和 LangGraph4j，实现了多种代码生成场景的自动化支持。平台支持对话式交互，用户只需描述需求，AI 即可自动生成完整的代码项目。

### ✨ 核心亮点

- 🤖 **AI 驱动**：集成 LangChain4j/LangGraph4j，支持智能对话式代码生成
- 🎯 **多场景支持**：支持 HTML、Vue 等多种代码生成类型
- 💬 **对话历史**：完整的聊天记录管理，支持会话上下文
- 🔐 **权限管理**：完善的用户认证和权限控制系统
- 📦 **项目下载**：支持生成项目的打包下载
- ⚡ **限流保护**：基于 Redisson 的分布式限流机制
- 🎨 **现代化 UI**：基于 Ant Design Vue 的美观界面

---

## 🎯 功能特性

### 核心功能模块

#### 1. AI 代码生成
- **多类型生成**：支持 HTML、Vue 等多种代码生成类型
- **智能路由**：根据需求自动选择合适的生成策略
- **实时流式响应**：Server-Sent Events (SSE) 实时返回生成进度
- **代码解析**：智能解析生成的代码，提取文件结构
- **项目构建**：自动构建完整的项目结构和依赖配置

#### 2. 应用管理
- 创建和管理多个代码生成应用
- 支持应用的部署和版本管理
- 应用优先级排序
- 应用封面和描述自定义

#### 3. 对话历史
- 完整的聊天记录存储
- 支持按应用查询历史对话
- 支持用户和 AI 消息类型区分

#### 4. 用户系统
- 用户注册和登录
- 用户信息管理
- 基于角色的权限控制（User/Admin）
- Session 管理

---

## 🛠️ 技术架构

### 后端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| **Java** | 21 | 编程语言 |
| **Spring Boot** | 3.5.6 | 应用框架 |
| **MyBatis-Flex** | 1.11.0 | 持久层框架 |
| **LangChain4j** | 1.1.0-beta7 | AI 应用框架 |
| **LangGraph4j** | 1.6.0-rc2 | AI 工作流编排 |
| **Redisson** | 3.50.0 | 分布式 Redis 客户端 |
| **MySQL** | - | 关系型数据库 |
| **Redis** | - | 缓存和 Session 存储 |
| **Alibaba DashScope** | 2.21.1 | 阿里云 AI 服务 |
| **Selenium** | 4.33.0 | 网页截图工具 |
| **Knife4j** | 4.4.0 | API 文档 |

### 前端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| **Vue** | 3.5.18 | 前端框架 |
| **Vite** | 7.0.6 | 构建工具 |
| **Ant Design Vue** | 4.2.6 | UI 组件库 |
| **TypeScript** | 5.8.0 | 类型系统 |
| **Pinia** | 3.0.3 | 状态管理 |
| **Vue Router** | 4.5.1 | 路由管理 |
| **Axios** | 1.12.2 | HTTP 客户端 |
| **Marked** | 16.4.0 | Markdown 渲染 |
| **Highlight.js** | 11.11.1 | 代码高亮 |

### 系统架构

```
┌─────────────────────────────────────────────────────────────┐
│                        前端层 (Vue 3)                        │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐   │
│  │ 应用管理 │  │ 代码生成 │  │ 用户中心 │  │ 管理后台 │   │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘   │
└─────────────────────────────────────────────────────────────┘
                            │
                    HTTP/SSE 通信
                            │
┌─────────────────────────────────────────────────────────────┐
│                    后端服务层 (Spring Boot)                  │
│  ┌────────────────────────────────────────────────────────┐ │
│  │                   Controller 层                         │ │
│  │  AppController │ UserController │ ChatHistoryController│ │
│  └────────────────────────────────────────────────────────┘ │
│  ┌────────────────────────────────────────────────────────┐ │
│  │                    Service 层                           │ │
│  │  AppService │ UserService │ AiCodeGeneratorService     │ │
│  └────────────────────────────────────────────────────────┘ │
│  ┌────────────────────────────────────────────────────────┐ │
│  │                AI 核心层 (LangChain4j)                  │ │
│  │  AiCodeGeneratorFacade │ CodeParser │ ProjectBuilder   │ │
│  └────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        │                   │                   │
┌───────▼────────┐ ┌────────▼────────┐ ┌───────▼────────┐
│   MySQL 数据库  │ │   Redis 缓存    │ │  AI 大模型服务  │
│  - 用户数据     │ │  - Session      │ │  - 通义千问     │
│  - 应用数据     │ │  - 分布式锁     │ │  - OpenAI       │
│  - 对话历史     │ │  - 限流计数     │ │                │
└────────────────┘ └─────────────────┘ └────────────────┘
```

---

## 🚀 快速开始

### 环境要求

- **JDK**: 21+
- **Node.js**: 20.19.0+ 或 22.12.0+
- **Maven**: 3.6+
- **MySQL**: 8.0+
- **Redis**: 6.0+

### 1. 克隆项目

```bash
git clone https://github.com/knight66868/YuAI.git
cd yu-ai-code-mother
```

### 2. 数据库初始化

执行数据库脚本：

```bash
mysql -u root -p < sql/create_table.sql
```

### 3. 后端配置

修改配置文件 `src/main/resources/application-local.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/yuai_code_mother?useUnicode=true&characterEncoding=utf-8
    username: your_username
    password: your_password
  
  data:
    redis:
      host: localhost
      port: 6379
      password: your_redis_password

# AI 大模型配置
langchain4j:
  open-ai:
    api-key: your_openai_api_key
    base-url: your_api_base_url
```

### 4. 启动后端

```bash
# 使用 Maven 启动
mvn spring-boot:run

# 或者先编译后运行
mvn clean package
java -jar target/yu-ai-code-mother-0.0.1-SNAPSHOT.jar
```

后端服务将在 `http://localhost:8080` 启动

### 5. 启动前端

```bash
cd yu-ai-code-mother-frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务将在 `http://localhost:5173` 启动

### 6. 访问应用

- **前端页面**: http://localhost:5173
- **API 文档**: http://localhost:8080/doc.html (Knife4j)
- **健康检查**: http://localhost:8080/health

---

## 📁 项目结构

```
yu-ai-code-mother/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/yupi/yuaicodemother/
│   │   │       ├── ai/                    # AI 相关服务
│   │   │       │   ├── guardrail/        # AI 安全防护
│   │   │       │   ├── model/            # AI 模型定义
│   │   │       │   └── tools/            # AI 工具函数
│   │   │       ├── controller/           # 控制器层
│   │   │       ├── service/              # 服务层
│   │   │       ├── core/                 # 核心代码生成逻辑
│   │   │       │   ├── builder/          # 项目构建器
│   │   │       │   ├── parser/           # 代码解析器
│   │   │       │   ├── handler/          # 处理器
│   │   │       │   └── saver/            # 文件保存器
│   │   │       ├── langgraph4j/          # LangGraph 工作流
│   │   │       ├── ratelimter/           # 限流组件
│   │   │       ├── config/               # 配置类
│   │   │       ├── model/                # 数据模型
│   │   │       ├── mapper/               # 数据访问层
│   │   │       └── utils/                # 工具类
│   │   └── resources/
│   │       ├── application.yml           # 主配置文件
│   │       └── application-local.yml     # 本地配置
│   └── test/                             # 测试代码
├── yu-ai-code-mother-frontend/           # 前端项目
│   ├── src/
│   │   ├── views/                        # 页面组件
│   │   │   ├── HomePage.vue             # 首页
│   │   │   ├── app/                     # 应用相关页面
│   │   │   ├── user/                    # 用户相关页面
│   │   │   └── admin/                   # 管理后台
│   │   ├── components/                   # 公共组件
│   │   ├── api/                          # API 接口
│   │   ├── router/                       # 路由配置
│   │   ├── stores/                       # 状态管理
│   │   └── utils/                        # 工具函数
│   ├── package.json                      # 依赖配置
│   └── vite.config.ts                    # Vite 配置
├── sql/
│   └── create_table.sql                  # 数据库建表脚本
├── pom.xml                               # Maven 配置
└── README.md                             # 项目说明
```

---

## 🎮 使用指南

### 创建应用

1. 登录系统
2. 点击"创建应用"
3. 填写应用名称、选择代码生成类型
4. 输入初始化 Prompt（可选）
5. 提交创建

### 生成代码

1. 进入应用详情页
2. 在对话框中描述你的需求
   - 示例：「帮我创建一个登录页面，包含用户名和密码输入框」
3. AI 将实时生成代码
4. 预览生成效果
5. 下载完整项目

### 管理应用

- **查看应用列表**：支持分页和搜索
- **编辑应用**：修改应用信息
- **部署应用**：部署到生产环境
- **删除应用**：删除不需要的应用

---

## 🔧 配置说明

### AI 模型配置

支持多种 AI 大模型：

```yaml
# OpenAI 配置
langchain4j:
  open-ai:
    api-key: sk-xxx
    model-name: gpt-4
    base-url: https://api.openai.com/v1

# 阿里云通义千问配置（可选）
alibaba:
  dashscope:
    api-key: your_dashscope_api_key
```

### Redis 配置

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      password: your_password
      database: 0
      timeout: 5000ms
      lettuce:
        pool:
          max-active: 8
          max-wait: -1ms
          max-idle: 8
          min-idle: 0
```

### 限流配置

在 Controller 方法上使用 `@RateLimit` 注解：

```java
@RateLimit(limitType = RateLimitType.USER, count = 10, time = 60)
public BaseResponse<String> generateCode() {
    // 每个用户每分钟最多调用 10 次
}
```

---

## 📦 部署指南

### Docker 部署（推荐）

```bash
# 构建镜像
docker build -t yuai-code-mother:latest .

# 运行容器
docker run -d \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://your-db:3306/yuai \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=password \
  -e SPRING_REDIS_HOST=your-redis \
  --name yuai-code-mother \
  yuai-code-mother:latest
```

### 传统部署

1. **后端部署**

```bash
# 打包
mvn clean package -DskipTests

# 运行
java -jar target/yu-ai-code-mother-0.0.1-SNAPSHOT.jar \
  --spring.profiles.active=prod
```

2. **前端部署**

```bash
# 构建
cd yu-ai-code-mother-frontend
npm run build

# 部署 dist 目录到 Nginx 或其他 Web 服务器
```

3. **Nginx 配置示例**

```nginx
server {
    listen 80;
    server_name your-domain.com;

    # 前端
    location / {
        root /path/to/dist;
        try_files $uri $uri/ /index.html;
    }

    # 后端 API
    location /api/ {
        proxy_pass http://localhost:8080/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

---

## 🧪 测试

### 运行单元测试

```bash
mvn test
```

### 前端测试

```bash
cd yu-ai-code-mother-frontend
npm run test
```

---

## 📊 性能优化

- **缓存策略**：使用 Caffeine 本地缓存 + Redis 分布式缓存
- **连接池**：HikariCP 高性能数据库连接池
- **限流保护**：基于 Redisson 的分布式限流
- **异步处理**：使用 Reactor 响应式编程处理 AI 流式响应

---

## 🔐 安全性

- **认证授权**：基于 Session 的用户认证
- **权限控制**：自定义 `@AuthCheck` 注解进行权限校验
- **SQL 注入防护**：MyBatis-Flex 参数化查询
- **XSS 防护**：前端输入验证和转义
- **限流保护**：防止恶意请求和 DDoS 攻击

---

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

### 开发流程

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

### 代码规范

- 后端遵循阿里巴巴 Java 开发规范
- 前端使用 ESLint + Prettier
- 提交信息遵循 [Conventional Commits](https://www.conventionalcommits.org/)

---

## 📝 开发日志

- **v0.0.1** - 2024-01
  - ✅ 完成基础框架搭建
  - ✅ 集成 LangChain4j/LangGraph4j
  - ✅ 实现 AI 代码生成核心功能
  - ✅ 完成前端界面开发

---

## 📄 许可证

本项目采用 [MIT License](LICENSE) 开源协议。

---

## 👨‍💻 作者

**程序员大禹**

- GitHub: [@knight66868](https://github.com/knight66868)

---

## 🙏 致谢

- [Spring Boot](https://spring.io/projects/spring-boot)
- [LangChain4j](https://github.com/langchain4j/langchain4j)
- [Vue.js](https://vuejs.org/)
- [Ant Design Vue](https://antdv.com/)
- [MyBatis-Flex](https://mybatis-flex.com/)

---

## 📮 联系方式

如有问题或建议，欢迎通过以下方式联系：

- 提交 [Issue](https://github.com/knight66868/YuAI/issues)
- 发送邮件至: your-email@example.com

---

<div align="center">

**⭐ 如果这个项目对你有帮助，请给它一个星标！**

Made with ❤️ by [程序员大禹](https://github.com/knight66868)

</div>

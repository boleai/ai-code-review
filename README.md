# AI Code Reviewer - 启动指南

## 项目结构

```
ai-code-reviewer/
├── backend/           # Spring Boot 后端
└── frontend/          # Vue.js 前端
```

## 快速启动

### 1. 配置阿里云 DashScope API Key

先到阿里云 [DashScope控制台](https://dashscope.console.aliyun.com/) 获取 API Key

编辑 `backend/src/main/resources/application.yml`，设置你的 API Key：

```yaml
qwen:
  api-key: your-dashscope-api-key-here
```

或者通过环境变量设置：
```bash
export DASHSCOPE_API_KEY=your-dashscope-api-key-here
```

### 2. 启动后端

```bash
cd backend
./mvnw spring-boot:run
```

后端将在 http://localhost:8080 启动

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端将在 http://localhost:5173 启动

### 4. 访问应用

打开浏览器访问: http://localhost:5173

## API 端点

| 端点 | 方法 | 描述 |
|------|------|------|
| `/api/review/quick` | POST | 快速代码审查（无需登录） |
| `/api/review/{id}` | GET | 获取审查详情 |

### 示例请求

```bash
curl -X POST http://localhost:8080/api/review/quick \
  -H "Content-Type: application/json" \
  -d '{
    "code": "public class Test { public static void main(String[] args) { System.out.println(\"Hello\"); } }",
    "language": "Java"
  }'
```

## 技术栈

### 后端
- Java 17
- Spring Boot 3.2
- Spring Security + JWT
- H2 Database (开发环境)
- 阿里通义千问 API (qwen-plus)

### 前端
- Vue.js 3
- TypeScript
- Vite
- Axios

## 支持的编程语言

- Java
- Python
- JavaScript
- TypeScript
- Go
- C++
- C#
- PHP
- Ruby
- Rust
- Kotlin
- Swift

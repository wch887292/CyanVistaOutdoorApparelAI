> **English / 英文文档**：[README_EN.md](README_EN.md) · [FAQ (English)](FAQ_EN.md)

# 户纺智芯大模型 OutdoorTextile-LLM

**服饰户外行业垂直AI大模型 V3.0 — RAG知识库问答系统 MVP**


---

## 🌐 品牌与官网

本仓库由 **晋江市飞虹智科技企业管理有限公司 · 飞扬企源研发中心** 维护。

- 🏠 **官方网站**：[https://www.klai.top](https://www.klai.top) — 飞虹智 klAI · 泉州制造业 AI 服务商
- 📦 **开源矩阵**：[https://www.klai.top/opensource.html](https://www.klai.top/opensource.html)



## 📋 项目简介

基于成熟开源基座模型 + RAG（检索增强生成）+ 行业术语库，构建面向**服饰与户外用品行业**的垂直AI决策辅助系统。

### 核心能力

| 能力 | 说明 |
|------|------|
| 行业问答 | 基于知识库的RAG问答，支持面料、工艺、供应链、合规等问题 |
| 知识库管理 | 上传PDF/Word/Excel → Tika解析 → 段落切片 → Ollama向量化 → MySQL/Milvus入库 |
| 检索策略 | MySQL进程内余弦检索（默认）/ Milvus生产级（可选profile），Ollama不可用时自动降级关键词检索 |
| 对话历史 | 多会话管理，上下文窗口6条消息，自动会话标题生成 |
| 行业术语 | 内置服饰户外行业术语词典，注入提示词提升回答专业性 |
| 鉴权 | JWT认证，默认管理员登录，预留多租户扩展 |

### 项目署名
- **公司**：晋江市飞虹智科技企业管理有限公司
- **中心**：飞扬企源研发中心
- **负责人**：吴赐虹

---

## 🚀 快速开始

### 前置条件
- JDK 17+
- Maven 3.9+
- Node.js 20+ / npm 9+
- Docker + Docker Compose（推荐）

### 方式一：Docker一键部署（推荐）

```bash
cd docker

# 最小运行：MySQL + Ollama + 前后端（默认MySQL向量检索）
docker compose up -d

# 启用Milvus生产向量库
docker compose --profile milvus up -d
```

启动后：
- 前端：http://localhost:3000
- 后端API：http://localhost:8080/api/health
- 登录：admin / admin123（首次登录后请及时修改）

### 方式二：本地开发

```bash
# 1. 拉取Ollama模型（约4-8GB）
ollama pull qwen2.5:7b
ollama pull nomic-embed-text

# 2. 启动MySQL（Docker或本地）
# 数据库名：outdoor_llm，用户名：root，密码：root123

# 3. 后端
cd backend
mvn spring-boot:run

# 4. 前端（新终端）
cd frontend
npm install
npm run dev
```

---

## 📁 项目结构

```
outdoor-textile-llm/
├── backend/                    # SpringBoot 3.2 后端
│   ├── src/main/java/com/flyqy/outdoorllm/
│   │   ├── config/             # 配置类（Ollama、Milvus、Web、App）
│   │   ├── controller/         # REST控制器（Chat、Knowledge、Auth、Health）
│   │   ├── dto/                # 数据传输对象
│   │   ├── entity/             # JPA实体（DocChunk、KnowledgeDoc、ChatMessage等）
│   │   ├── repository/         # 数据访问层
│   │   ├── security/           # JWT鉴权（JwtUtil、Filter、UserDetailsService）
│   │   ├── service/            # 业务逻辑
│   │   │   ├── vector/         # 向量存储抽象（MySqlVectorStore、MilvusVectorStore）
│   │   │   ├── OllamaClient    # Ollama HTTP客户端
│   │   │   ├── EmbeddingService # 嵌入服务
│   │   │   └── RagSearchSupport # 关键词检索降级
│   │   └── util/               # 工具类（DocumentParser - Tika）
│   ├── src/main/resources/
│   │   └── application.yml     # 全局配置
│   └── pom.xml
├── frontend/                   # Vue 3 + TypeScript + TailwindCSS
│   ├── src/
│   │   ├── api/                # Axios封装 + 响应解包
│   │   ├── router/             # 路由配置 + 守卫
│   │   ├── stores/             # Pinia状态管理（chat、knowledge、auth）
│   │   ├── views/              # 页面组件（Chat、Knowledge、Login）
│   │   └── styles/             # Tailwind自定义主题
│   └── package.json
└── docker/                     # 容器化部署
    ├── docker-compose.yml      # 服务编排（MySQL/Ollama/Milvus/前后端）
    ├── Dockerfile.backend      # 后端多阶段构建
    ├── Dockerfile.frontend     # 前端Nginx静态托管
    └── nginx.conf              # 反向代理配置
```

---

## 🔑 关键配置

### 环境变量（docker/.env.example）

| 变量 | 默认值 | 说明 |
|------|--------|------|
| `DB_PASSWORD` | root123 | MySQL密码 |
| `OLLAMA_BASE_URL` | http://ollama:11434 | Ollama服务地址 |
| `OLLAMA_MODEL_NAME` | qwen2.5:7b | 生成模型 |
| `JWT_SECRET` | dev-secret-change-in-production | JWT密钥（生产务必修改）|
| `APP_ADMIN_USERNAME` | admin | 默认管理员用户名 |
| `APP_ADMIN_PASSWORD` | admin123 | 默认管理员密码 |

### Profile切换

| Profile | 说明 | 需要的依赖 |
|---------|------|-----------|
| `default`（无） | MySQL进程内向量检索 | MySQL + Ollama |
| `milvus` | Milvus生产级向量检索 | MySQL + Ollama + Milvus + etcd + minio |

---

## 🧪 API接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/login` | 登录获取Token |
| GET | `/api/health` | 健康检查 |
| GET | `/api/chat/sessions` | 会话列表 |
| POST | `/api/chat/sessions` | 创建会话 |
| DELETE | `/api/chat/sessions/{id}` | 删除会话 |
| GET | `/api/chat/sessions/{id}/messages` | 会话消息 |
| POST | `/api/chat` | 发送消息（RAG + 上下文） |
| GET | `/api/knowledge/docs` | 知识库文档列表 |
| POST | `/api/knowledge/docs/upload` | 上传文档 |
| POST | `/api/knowledge/docs/{id}/chunks` | 获取文档切片 |
| DELETE | `/api/knowledge/docs/{id}` | 删除文档 |
| GET | `/api/knowledge/search?query=...&topK=3` | 知识检索 |
| GET | `/api/terms` | 行业术语列表 |

所有接口返回统一格式：`{ code: 200, message: "success", data: ... }`

---

## 🏗️ 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | Vue 3.4 · TypeScript 5.4 · TailwindCSS 3.4 · Pinia 2.1 · Vue Router 4.3 |
| 后端 | SpringBoot 3.2 · Java 17 · Spring Security 6 · JWT (jjwt 0.12) |
| 数据库 | MySQL 8.0 · Redis（预留） |
| 向量 | Milvus 2.4（可选）· MySQL FloatVector（默认） |
| LLM | Ollama · Qwen2.5 · Nomic Embed |
| 部署 | Docker Compose · Nginx反向代理 |

---

## 📝 开发日志

- 2026-08-11：项目初始化，RAG知识库核心管线搭建
- 2026-08-12：复盘优化 — 实现真实RAG流水线（Tika→切片→向量化→MySQL入库）、JWT鉴权、Milvus生产实现类、去掉Milvus硬依赖

---

## ⚠️ 免责声明

本系统AI输出仅供决策参考，涉及价格、工艺参数、合规判定等重要内容，请务必人工复核。  
作者与开发者不承担因使用本系统输出内容而产生的任何直接或间接责任。

---


---

## 🤝 社区支持

关注飞虹智 klAI 动态，获取最新开源项目更新与技术教程：

![社区支持二维码](https://github.com/CyanVistaOutdoorApparelAI/releases/download/v1.0.0-community/qrcode-community.png)

扫码加入 **飞虹智企微小助手**，获取：
- 技术答疑与部署指导
- 开源项目更新通知
- 本地化服务预约（泉州地区）
- 企业 AI 数字化咨询

---

*晋江市飞虹智科技企业管理有限公司 · 飞扬企源研发中心 · 负责人：吴赐虹*

## 📄 License

MIT License — 晋江市飞虹智科技企业管理有限公司 · 飞扬企源研发中心

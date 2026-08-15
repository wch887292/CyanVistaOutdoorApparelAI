# CyanVista OutdoorTextile-LLM · Apparel & Outdoor Vertical LLM

**A vertical AI decision-support system for the apparel & outdoor industry — V3.0 RAG knowledge-base Q&A MVP**

---

## 🌐 Brand & Official Site

Maintained by **Jinjiang Feihongzhi Technology Enterprise Management Co., Ltd. · Feiyang Qiyuan R&D Center**.

- 🏠 **Official site**: [https://www.klai.top](https://www.klai.top) — Feihongzhi klAI · Quanzhou manufacturing-AI service provider
- 📦 **Open-source matrix**: [https://www.klai.top/opensource.html](https://www.klai.top/opensource.html)

## 📋 Introduction

Built on a mature open-source base model + RAG (Retrieval-Augmented Generation) + an industry term library, this is a vertical AI decision-support system for the **apparel and outdoor-products industry**.

### Core capabilities

| Capability | Description |
|------|------|
| Industry Q&A | RAG Q&A over the knowledge base; supports fabric, process, supply chain, compliance, etc. |
| Knowledge management | Upload PDF/Word/Excel → Tika parse → paragraph chunking → Ollama embedding → MySQL/Milvus ingestion |
| Retrieval strategy | MySQL in-process cosine retrieval (default) / Milvus production-grade (optional profile); auto-degrades to keyword retrieval when Ollama unavailable |
| Conversation history | Multi-session management, 6-message context window, auto session-title generation |
| Industry terms | Built-in apparel/outdoor term dictionary injected into prompts for more professional answers |
| Auth | JWT authentication, default admin login, multi-tenant extension reserved |

### Attribution

- **Company**: Jinjiang Feihongzhi Technology Enterprise Management Co., Ltd.
- **Center**: Feiyang Qiyuan R&D Center
- **Lead**: Wu Cihong

---

## 🚀 Quick Start

### Prerequisites

- JDK 17+
- Maven 3.9+
- Node.js 20+ / npm 9+
- Docker + Docker Compose (recommended)

### Option 1: Docker one-click (recommended)

```bash
cd docker

# Minimal: MySQL + Ollama + frontend/backend (default MySQL vector search)
docker compose up -d

# Enable Milvus production vector store
docker compose --profile milvus up -d
```

After startup:
- Frontend: http://localhost:3000
- Backend API: http://localhost:8080/api/health
- Login: admin / admin123 (change promptly after first login)

### Option 2: Local development

```bash
# 1. Pull Ollama models (~4-8GB)
ollama pull qwen2.5:7b
ollama pull nomic-embed-text

# 2. Start MySQL (Docker or local)
# DB name: outdoor_llm, user: root, password: root123

# 3. Backend
cd backend
mvn spring-boot:run

# 4. Frontend (new terminal)
cd frontend
npm install
npm run dev
```

---

## 📁 Project Structure

```
outdoor-textile-llm/
├── backend/                    # SpringBoot 3.2 backend
│   ├── src/main/java/com/flyqy/outdoorllm/
│   │   ├── config/             # config (Ollama, Milvus, Web, App)
│   │   ├── controller/         # REST controllers (Chat, Knowledge, Auth, Health)
│   │   ├── dto/                # DTOs
│   │   ├── entity/             # JPA entities (DocChunk, KnowledgeDoc, ChatMessage, ...)
│   │   ├── repository/         # data access
│   │   ├── security/           # JWT (JwtUtil, Filter, UserDetailsService)
│   │   ├── service/            # business logic
│   │   │   ├── vector/         # vector-store abstraction (MySqlVectorStore, MilvusVectorStore)
│   │   │   ├── OllamaClient    # Ollama HTTP client
│   │   │   ├── EmbeddingService
│   │   │   └── RagSearchSupport # keyword-retrieval fallback
│   │   └── util/               # utils (DocumentParser - Tika)
│   ├── src/main/resources/
│   │   └── application.yml     # global config
│   └── pom.xml
├── frontend/                   # Vue 3 + TypeScript + TailwindCSS
│   ├── src/
│   │   ├── api/                # Axios wrapper + response unwrap
│   │   ├── router/             # routes + guard
│   │   ├── stores/             # Pinia (chat, knowledge, auth)
│   │   ├── views/              # pages (Chat, Knowledge, Login)
│   │   └── styles/             # Tailwind theme
│   └── package.json
└── docker/                     # containerized deployment
    ├── docker-compose.yml      # services (MySQL/Ollama/Milvus/frontend/backend)
    ├── Dockerfile.backend      # multi-stage backend build
    ├── Dockerfile.frontend     # Nginx static hosting
    └── nginx.conf              # reverse proxy config
```

---

## 🔑 Key Configuration

### Environment variables (docker/.env.example)

| Variable | Default | Description |
|------|--------|------|
| `DB_PASSWORD` | root123 | MySQL password |
| `OLLAMA_BASE_URL` | http://ollama:11434 | Ollama service address |
| `OLLAMA_MODEL_NAME` | qwen2.5:7b | generation model |
| `JWT_SECRET` | dev-secret-change-in-production | JWT secret (change in prod) |
| `APP_ADMIN_USERNAME` | admin | default admin username |
| `APP_ADMIN_PASSWORD` | admin123 | default admin password |

### Profile switching

| Profile | Description | Requires |
|---------|------|-----------|
| `default` (none) | MySQL in-process vector search | MySQL + Ollama |
| `milvus` | Milvus production-grade vector search | MySQL + Ollama + Milvus + etcd + minio |

---

## 🧪 API

| Method | Path | Description |
|------|------|------|
| POST | `/api/auth/login` | login, get token |
| GET | `/api/health` | health check |
| GET | `/api/chat/sessions` | session list |
| POST | `/api/chat/sessions` | create session |
| DELETE | `/api/chat/sessions/{id}` | delete session |
| GET | `/api/chat/sessions/{id}/messages` | session messages |
| POST | `/api/chat` | send message (RAG + context) |
| GET | `/api/knowledge/docs` | knowledge-doc list |
| POST | `/api/knowledge/docs/upload` | upload document |
| POST | `/api/knowledge/docs/{id}/chunks` | get doc chunks |
| DELETE | `/api/knowledge/docs/{id}` | delete document |
| GET | `/api/knowledge/search?query=...&topK=3` | knowledge retrieval |
| GET | `/api/terms` | industry term list |

All responses follow a unified format: `{ code: 200, message: "success", data: ... }`

---

## 🏗️ Tech Stack

| Layer | Technology |
|------|------|
| Frontend | Vue 3.4 · TypeScript 5.4 · TailwindCSS 3.4 · Pinia 2.1 · Vue Router 4.3 |
| Backend | SpringBoot 3.2 · Java 17 · Spring Security 6 · JWT (jjwt 0.12) |
| Database | MySQL 8.0 · Redis (reserved) |
| Vector | Milvus 2.4 (optional) · MySQL FloatVector (default) |
| LLM | Ollama · Qwen2.5 · Nomic Embed |
| Deployment | Docker Compose · Nginx reverse proxy |

---

## 📝 Dev Log

- 2026-08-11: project init, RAG knowledge-base core pipeline
- 2026-08-12: retrospective optimization — real RAG pipeline (Tika → chunk → embed → MySQL), JWT auth, Milvus production class, removed hard Milvus dependency

---

## ⚠️ Disclaimer

AI output from this system is for decision **reference only**. For important content such as pricing, process parameters, and compliance judgements, please manually verify. The authors and developers bear no direct or indirect liability for any consequences arising from use of the system's output.

---

## 🤝 Community Support

Stay tuned to Feihongzhi klAI for the latest open-source updates and tutorials.

*Jinjiang Feihongzhi Technology Enterprise Management Co., Ltd. · Feiyang Qiyuan R&D Center · Lead: Wu Cihong*

## 📄 License

MIT License — Jinjiang Feihongzhi Technology Enterprise Management Co., Ltd. · Feiyang Qiyuan R&D Center

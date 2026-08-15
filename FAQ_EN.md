# CyanVista OutdoorTextile-LLM FAQ (English)

> Apparel & outdoor industry vertical LLM — RAG knowledge-base Q&A MVP

---

## Table of Contents

- [Basics](#basics)
- [Deployment](#deployment)
- [Knowledge Base](#knowledge-base)
- [Retrieval & Models](#retrieval--models)
- [Configuration](#configuration)
- [API & Auth](#api--auth)
- [Disclaimer](#disclaimer)

---

## Basics

### Q: What is OutdoorTextile-LLM?

A vertical AI decision-support system for the **apparel and outdoor-products industry**, built on an open-source base model + RAG + an industry term library. It answers fabric, process, supply-chain, and compliance questions over your own knowledge base.

### Q: Do I need a paid LLM API key?

No. It runs on **Ollama** locally (e.g. `qwen2.5:7b`), so no external API key is required for the default setup.

### Q: Which industry is it for?

Apparel and outdoor products — fabric, craftsmanship, supply chain, and compliance Q&A, with an injected industry term dictionary for more professional answers.

---

## Deployment

### Q: What's the easiest way to run it?

Use Docker Compose:
```bash
cd docker
docker compose up -d
```
Then open http://localhost:3000 (frontend) and http://localhost:8080/api/health (backend). Login `admin / admin123`.

### Q: How do I enable the Milvus vector store?

```bash
cd docker
docker compose --profile milvus up -d
```
This adds Milvus + etcd + minio for production-grade vector retrieval. The default (no profile) uses MySQL in-process cosine search.

### Q: Can I run it without Docker?

Yes. Start MySQL (DB `outdoor_llm`, user `root`, password `root123`), pull Ollama models (`qwen2.5:7b`, `nomic-embed-text`), then `mvn spring-boot:run` (backend) and `npm run dev` (frontend).

---

## Knowledge Base

### Q: What document formats can I upload?

PDF, Word, and Excel. Files are parsed via Apache Tika, split into paragraph chunks, embedded by Ollama, and ingested into MySQL (or Milvus).

### Q: How do I add documents?

Use `POST /api/knowledge/docs/upload` (or the frontend Knowledge page). List docs with `GET /api/knowledge/docs`, retrieve chunks with `POST /api/knowledge/docs/{id}/chunks`, and delete with `DELETE /api/knowledge/docs/{id}`.

### Q: How is retrieval done?

Default: MySQL in-process cosine similarity. With the `milvus` profile: Milvus production-grade search. If Ollama is unavailable, it auto-degrades to keyword retrieval so the system still responds.

---

## Retrieval & Models

### Q: Which model is used for generation?

`qwen2.5:7b` by default (configurable via `OLLAMA_MODEL_NAME`). Embeddings use `nomic-embed-text`.

### Q: What is the conversation context window?

Up to 6 messages of context per session, with auto-generated session titles. Multiple sessions are supported.

### Q: How does the industry term dictionary help?

Built-in apparel/outdoor terms are injected into the prompt, improving the professionalism and accuracy of answers in the domain.

---

## Configuration

### Q: What are the key environment variables?

| Variable | Default | Description |
|------|--------|------|
| `DB_PASSWORD` | root123 | MySQL password |
| `OLLAMA_BASE_URL` | http://ollama:11434 | Ollama address |
| `OLLAMA_MODEL_NAME` | qwen2.5:7b | generation model |
| `JWT_SECRET` | dev-secret-change-in-production | JWT secret (change in prod) |
| `APP_ADMIN_USERNAME` | admin | default admin |
| `APP_ADMIN_PASSWORD` | admin123 | default admin password |

**Change the default admin credentials and JWT secret before any real deployment.**

### Q: How do I switch profiles?

Run with the `milvus` Spring profile to use Milvus; run without it for the MySQL-only default.

---

## API & Auth

### Q: How does authentication work?

JWT Bearer tokens. Login via `POST /api/auth/login` to obtain a token. A default admin account is provided; multi-tenant extension is reserved.

### Q: What is the response format?

Unified: `{ code: 200, message: "success", data: ... }`.

---

## Disclaimer

AI output is for **decision reference only**. For pricing, process parameters, and compliance judgements, manually verify. The authors/developers accept no liability for consequences of using the system's output.

*Jinjiang Feihongzhi Technology Enterprise Management Co., Ltd. · Feiyang Qiyuan R&D Center · Lead: Wu Cihong*

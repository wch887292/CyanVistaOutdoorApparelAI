# Changelog

所有版本变更记录均遵循 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.0.0/) 格式。

---

## [v1.0.0-MVP] — 2026-08-12

### 新增
- **RAG 知识库完整管线**
  - Tika 文档解析（PDF/Word/Excel/TXT）
  - 段落切片（最大 800 字符）
  - Ollama 向量化（Nomic Embed）
  - MySQL 向量存储与检索
- **JWT 鉴权系统**
  - `/api/auth/login` 登录接口
  - JwtUtil / AppUserDetailsService / JwtAuthenticationFilter
  - SecurityConfig 放行策略
  - 默认 admin/admin123
- **Milvus 生产级向量检索实现**
  - `MilvusVectorStore`（@Profile milvus）
  - `MilvusKnowledgeSearchServiceImpl`
  - 向量库自动降级关键词检索
- **前端登录体系**
  - LoginView.vue
  - stores/auth.ts
  - 路由守卫 + token 拦截器
  - 登出按钮

### 技术栈
- 后端：SpringBoot 3.2 · Java 17 · Spring Security 6 · JWT 0.12
- 前端：Vue 3.4 · TypeScript 5.4 · TailwindCSS 3.4 · Pinia 2.1
- 数据库：MySQL 8.0（向量存储）· Milvus 2.4（可选）
- LLM：Ollama · Qwen2.5 · Nomic Embed

### 部署
- Docker Compose 一键启动
- Nginx 反向代理
- GitHub Actions CI 工作流（后端测试 + 前端构建 + 打包验证）

### 署名
- 晋江市飞虹智科技企业管理有限公司
- 飞扬企源研发中心
- 吴赐虹

---

## [Unreleased]

### 计划中
- [ ] httpOnly Cookie + 刷新令牌机制替代 localStorage
- [ ] 多租户支持
- [ ] Milvus 生产接入完整测试
- [ ] 端到端 API 集成测试
- [ ] 性能优化（连接池/缓存/懒加载）

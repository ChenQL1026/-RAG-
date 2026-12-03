# AGENTS.md

本文件面向在此仓库工作的 AI 编码助手与开发者，说明项目背景、构建方式与关键约定，帮助快速上手、避免踩坑。

## 项目简介

ragflow4j 是一个用 **Java** 实现的 RAG（检索增强生成）引擎，对标 Python 生态的 Dify / RagFlow，帮助 Java 开发者理解 RAG 的完整机制。

## 环境要求

- **JDK 17**（本机路径 `D:\javaJDK17`；项目 `pom.xml` 的编译目标仍为 `1.8`，JDK 17 可向下编译，仅有「source 8 已弃用」无害警告）
- **Maven 3.9**（本机路径 `D:\ToolsMaven\apache-maven-3.9.9`，已配置阿里云镜像）
- Spring Boot 2.7.18、Lombok、H2、springdoc-openapi

## 模块结构（Maven 多模块）

| 模块 | 作用 |
|------|------|
| `ragflow4j-common` | LLM 客户端封装（基于 PlexPt chatgpt SDK） |
| `ragflow4j-core` | 核心能力：文档加载(loader)、解析(parser)、切分(splitter)、向量化(embedding/ONNX)、重排序(scoring)、向量库(Milvus)、检索(retriever) |
| `ragflow4j-server` | Spring Boot Web 服务：JPA + H2 + Swagger，对外提供 REST API |

## 构建与运行

```bash
# 编译
mvn clean compile

# 打包（跳过测试）
mvn -DskipTests package

# 运行服务（或直接在 IDE 运行 RagFlow4JServerApplication）
java -jar ragflow4j-server/target/ragflow4j-server-1.0-SNAPSHOT.jar
```

服务启动后：

- 端口 **8080**，context-path **`/api`**
- 健康检查：`GET http://localhost:8080/api/health`
- Swagger UI：`http://localhost:8080/api/swagger-ui/index.html`
- H2 控制台：`http://localhost:8080/api/h2-console`
- 启动时自动创建初始管理员：`admin / admin123`（见 `DataInitializer`）

## 接口约定（重要）

全局 context-path 已设为 `/api`，因此各 Controller 的 `@RequestMapping` **不要**再写 `/api` 前缀，否则会出现 `/api/api/xxx` 的重复路径。

| 模块 | 实际路径 |
|------|----------|
| 用户 | `/api/users` |
| 知识库 | `/api/knowledges` |
| 文档 | `/api/knowledge/documents` |
| 应用 | `/api/applications` |
| 技能 | `/api/skills` |
| 工作流 | `/api/workflows` |

## 数据库约定

- 使用 **H2 内存库**（`jdbc:h2:mem:ragflow4j`），每次重启数据清空。
- `spring.jpa.hibernate.ddl-auto = update`：**由 Hibernate 按实体类自动建表**。
- 原 `schema.sql` 已过时（与实体类严重不一致），已停用（`spring.sql.init.mode = never`）。**不要**再回头维护 `schema.sql`，新增表/字段应直接改实体类。
- 初始数据由 `DataInitializer`（`CommandLineRunner`）在启动时插入，不要用 `data.sql`。

## 关键注意事项（前人踩过的坑，请勿回退）

1. **Swagger 用的是 springdoc-openapi，不是 springfox**。
   springfox 2.9.2 与 Spring Boot 2.6+ 不兼容（启动时 `documentationPluginsBootstrapper` NPE）。`SwaggerConfig` 里返回的是 `OpenAPI` Bean（`io.swagger.v3.oas.models`）。

2. **实体类直接序列化为 JSON**（Controller 直接返回实体，无 DTO 隔离），因此：
   - 双向关联的反向集合字段（如 `User.ownedKnowledgeBases`、`Knowledge.documents`、`Skill.applications` 等）已加 `@JsonIgnore`，避免无限递归。
   - 所有实体类都加了 `@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})`，避免 Jackson 序列化 Hibernate 懒加载代理时抛 `No serializer found for ByteBuddyInterceptor`。
   - 新增实体时务必照做，否则查询接口会 500。

3. **必填字段（nullable=false）需在创建时补全**，否则数据库报 `not-null property references a null ...`：
   - `Knowledge` 的 `status`（默认 `ACTIVE`）、`embeddingModel`（默认 `default-model`）已在 `@PrePersist` 中补默认值；`owner`/`createdBy` 由 `KnowledgeController.createKnowledge` 依据 `ownerId` 填充。
   - `Document` 的 `fileName`/`fileType`/`createdBy` 由 `DocumentController.uploadDocument` 填充（`createdBy` 取知识库 `owner`）。
   - `Skill`/`Workflow` 的 `createdBy`/`updatedBy` 目前仍需调用方在请求体里显式传入（它们的 service 未自动填充，属于遗留问题）。

4. **文档处理链路有 MIME 类型映射**：
   `DocumentController.resolveMimeType()` 负责把 `documentType`（如 `txt`/`md`/`html`）映射为 MIME（`text/plain`/`text/markdown`/`text/html`），供 `DocumentParserFactory` / `SplitterFactory` 匹配。工厂里注册的 key 是 MIME 类型，不是扩展名。修改文档类型时记得同步维护这个映射。

5. **向量存储当前是内存版**：`VectorStoreConfig` 里的 `InMemoryVectorStore` 只做空实现（不真正持久化向量），用于让服务离线跑通接口。接入真实 Milvus 时替换该 Bean 即可（`MilvusVectorStore` 在 core 模块已有实现）。

## 开发注意

- 修改 `pom.xml` 或新增文件后，IDE 里需 **Reload Maven** 再运行。
- 用 Postman/Swagger 测接口时：创建类接口（知识库/技能/应用等）用 **raw + JSON**；文档上传 `POST /api/knowledge/documents/upload` 用 **form-data**（字段 `file` / `knowledgeBaseId` / `documentType`）。
- 中文乱码多为显示端编码问题，数据本身是 UTF-8 正确的。

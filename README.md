# ragflow4j

一个用 Java 实现的 RAG（检索增强生成）引擎。

## 这是什么

市面上的 RAG 框架，像 Dify、RagFlow，几乎都是 Python 写的。这个项目用 Java 重新实现了一遍，让以 Java 为主的开发者也能看懂 RAG 到底是怎么工作的——从文档摄取、向量化，到检索、生成。

## 技术栈

- **后端**：Spring Boot 2.7、Spring MVC、Spring Data JPA
- **数据库**：Hibernate ORM + H2（内存库，开箱即用）
- **接口文档**：springdoc-openapi（Swagger）
- **文档解析**：PDFBox（PDF）、Apache POI（Word）、jsoup（HTML）、commonmark（Markdown）
- **向量化**：ONNX Runtime + DJL，支持本地推理
- **向量库**：Milvus
- **重排序**：Cohere / Jina / ONNX CrossEncoder

## 模块结构

| 模块 | 说明 |
|------|------|
| `ragflow4j-common` | LLM 客户端封装 |
| `ragflow4j-core` | 文档加载、解析、切分、向量化、重排序、向量库、检索 |
| `ragflow4j-server` | Spring Boot Web 服务，对外提供 REST API |

## 快速开始

环境要求：JDK 17、Maven 3.x。

```bash
mvn clean compile          # 编译
mvn -DskipTests package    # 打包
java -jar ragflow4j-server/target/ragflow4j-server-1.0-SNAPSHOT.jar
```

也可以直接在 IDE 里运行 `RagFlow4JServerApplication`。

启动后：

- 端口 **8080**，统一前缀 **`/api`**
- 健康检查：`GET http://localhost:8080/api/health`
- Swagger UI：`http://localhost:8080/api/swagger-ui/index.html`
- 初始管理员账号：`admin / admin123`

## 接口一览

| 模块 | 路径 |
|------|------|
| 用户 | `/api/users` |
| 知识库 | `/api/knowledges` |
| 文档 | `/api/knowledge/documents` |
| 应用 | `/api/applications` |
| 技能 | `/api/skills` |
| 工作流 | `/api/workflows` |

## 设计说明

- **建表**：用 H2 内存库，表结构由 Hibernate 按实体类自动生成，不需要手写建表脚本。
- **序列化**：接口直接返回实体对象。双向关联的集合字段加了 `@JsonIgnore`，实体类加了 `@JsonIgnoreProperties`，避免 JSON 序列化时无限递归或懒加载代理报错。
- **文档处理**：上传文档后依次经过「加载 → 解析 → 切分 → 向量化」，通过 `resolveMimeType()` 把文件类型映射成对应的 MIME 类型。
- **向量存储**：默认用内存实现，方便离线跑通流程；要接入真实 Milvus 时替换对应 Bean 即可。

## 已知问题

- 数据存在 H2 内存库，重启即清空，暂不适合生产环境。
- 向量存储是内存版，没有真正持久化向量。
- 技能、工作流的创建接口仍需手动传 `createdBy` / `updatedBy`。
- 还没接入认证授权（Spring Security / JWT）。

## 许可

基于 [MIT License](LICENSE)，原作者为 aaron。本仓库在其基础上做了修复与完善。

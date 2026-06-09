# TasteNote

TasteNote 是一个基于 Spring Boot 3、Redis、RabbitMQ、MinIO 和 Vue 3 的美食探店笔记分享社区。第一版聚焦用户端闭环：注册登录、发布多图笔记、首页瀑布流、搜索筛选、详情互动、评论回复、关注作者、站内通知和个人主页。

## 技术栈

- 后端：Java 17、Spring Boot 3、MyBatis-Plus、Flyway、MySQL、Redis、RabbitMQ、MinIO、JWT、springdoc-openapi。
- 前端：Vue 3、TypeScript、Vite、Element Plus、Pinia、Vue Router、Axios。
- 测试：后端 Spring Boot + MockMvc + H2，前端 Vitest smoke test。

## 本地启动

1. 启动基础依赖：

```bash
cp .env.example .env
docker compose up -d
```

2. 启动后端：

```bash
cd server
mvn spring-boot:run
```

3. 启动前端：

```bash
cd web
npm install
npm run dev
```

访问：

- 前端：http://localhost:5173
- 后端 Swagger：http://localhost:8080/swagger-ui.html
- RabbitMQ 管理台：http://localhost:15672
- MinIO 控制台：http://localhost:9001

## 验证命令

```bash
cd server
mvn test
```

```bash
cd web
npm run test:e2e
npm run build
```

## 演示链路

1. 在前端注册新用户并登录。
2. 进入“发布”，上传图片并发布探店笔记。
3. 回到首页，通过关键词、标签、城市或商圈筛选笔记。
4. 打开详情页，点赞、收藏、评论并关注作者。
5. 换另一个用户登录，查看站内通知和个人主页。

## 关键设计

- JWT 由后端 HMAC 签发，受保护接口统一返回明确 401。
- 图片上传失败会直接返回 API 错误，不会假装上传成功。
- 点赞、收藏、关注使用唯一约束和 active 状态保证幂等。
- 互动事件写入 `interaction_events`，默认发送 RabbitMQ，由消费者创建通知。
- 热榜使用 Redis ZSet，定时任务按点赞、收藏、评论和发布时间衰减计算热度分。
- 测试 profile 使用 H2、本地图片目录、内存热榜、本地事件发布器，避免测试依赖外部服务。

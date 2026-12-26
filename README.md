# Fast Takeout（极速外卖）

基于 **Spring Boot 3 + MyBatis-Plus + MySQL 8 + Redis 7（Redisson / Lua / Stream / GEO / ZSet）+ Vue 3 双端（Element Plus 管理端 + Vant 4 移动端 H5）** 打造的高并发全栈外卖项目。

## 目录结构

```text
takeout/
├── backend/         # Spring Boot 3 后端服务 (JDK 21)
├── frontend-admin/  # Vue 3 + Element Plus 商家管理端
├── frontend-h5/     # Vue 3 + Vant 4 移动端 H5 用户端
└── deploy/          # SQL 初始化脚本、Nginx 配置等
```

## 快速启动（Day 1）

### 1. 初始化数据库
在本地 MySQL 8 执行 [`deploy/sql/init.sql`](./deploy/sql/init.sql)。

### 2. 配置本地敏感信息
复制 `backend/src/main/resources/application-local.yml.example` 为 `application-local.yml`（已被 `.gitignore` 忽略，不会提交到 GitHub），填入你本地 MySQL 密码和 Linux 虚拟机 Redis 的 IP/密码。

### 3. 启动后端
```bash
cd backend
mvn spring-boot:run
```
- 接口文档（Knife4j）：http://localhost:8080/doc.html
- 健康检查（验证 MySQL + Redis 连通性）：http://localhost:8080/api/health
- 默认管理员账号：`admin` / `123456`

### 4. 启动双前端
```bash
# 商家管理端 (http://localhost:5173)
cd frontend-admin
npm install && npm run dev

# 用户 H5 端 (http://localhost:5174，浏览器 F12 切手机模式)
cd frontend-h5
npm install && npm run dev
```

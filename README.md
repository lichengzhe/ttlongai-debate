# 跳跳龙AI思辨广场

学生端思辨广场功能实现。

## 技术栈

- 前端：Vue 3 + Vant UI + Pinia + Axios
- 后端：Spring Boot + MyBatis-Plus
- 数据库：MySQL

## 快速启动

### 1. 初始化数据库

```bash
mysql -u root -p < sql/schema.sql
mysql -u root -p < sql/data.sql
```

### 2. 启动后端

```bash
cd packages/backend
./mvnw spring-boot:run
```

### 3. 启动前端

```bash
cd packages/frontend
npm run dev
```

### 4. 访问

打开浏览器访问 http://localhost:5173/square

## 项目结构

```
ttlongai-debate/
├── packages/
│   ├── frontend/     # Vue 3 前端
│   └── backend/      # Spring Boot 后端
├── sql/              # 数据库脚本
└── docs/             # 文档
```

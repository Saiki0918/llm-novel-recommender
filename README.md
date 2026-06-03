# LLM Novel Recommender

基于协同过滤与大语言模型语义分析的小说智能推荐系统。项目包含 Spring Boot 后端和微信小程序前端，支持热门推荐、标签推荐、协同过滤推荐、语义推荐、混合推荐、小说检索、收藏、评分、评论和用户偏好管理。

## 项目结构

```text
.
├── backend/                 # Spring Boot 后端服务
│   ├── src/main/java/       # 控制器、服务、实体、仓储、安全配置、推荐算法
│   ├── src/main/resources/  # 应用配置与静态资源
│   └── pom.xml
├── frontend/                # 微信小程序前端
│   ├── pages/               # 页面
│   ├── components/          # 小程序组件
│   ├── utils/               # 请求、缓存、日期等工具
│   └── app.js
├── 数据/novels.sql          # 数据库结构初始化脚本
├── uml/                     # 设计图源文件
├── .gitignore
└── README.md
```

## 技术栈

- 后端：Java 17、Spring Boot 3.2.1、Spring Data JPA、Spring Security、JWT、MySQL、Redis
- 推荐：热门排序、标签匹配、协同过滤、候选集召回、大模型语义重排
- 前端：微信小程序原生框架
- 大模型：通义千问 DashScope API

## 功能概览

- 用户注册、登录、JWT 鉴权和管理员权限判断
- 小说列表、详情、搜索、排行榜
- 评分、评论、收藏、书架和用户偏好
- 多策略推荐接口，包括热门、标签、协同过滤、语义分析和混合推荐
- 推荐日志记录，用于后续效果分析和策略优化

## 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 7.0+
- 微信开发者工具

## 后端启动

1. 创建数据库并导入初始化脚本：

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS novels_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -u root -p novels_db < 数据/novels.sql
```

2. 配置本地环境。

推荐通过环境变量提供敏感信息：

```bash
export DB_USERNAME=root
export DB_PASSWORD=your-database-password
export JWT_SECRET=replace-with-a-long-random-secret
export QWEN_API_KEY=your-qwen-api-key
```

也可以复制 `backend/src/main/resources/application-example.properties` 为 `application-local.properties`，再按本机环境修改。`application-local.properties` 已被 `.gitignore` 忽略。

3. 启动后端：

```bash
cd backend
mvn spring-boot:run
```

服务默认监听 `http://localhost:8080`。

## 前端启动

1. 使用微信开发者工具导入 `frontend` 目录。
2. 在 `frontend/config.js` 或小程序内服务设置页调整后端地址。
3. 开发环境下可在微信开发者工具中启用“不校验合法域名”。
4. 编译并运行小程序。

## 主要接口

- `POST /auth/login`：登录
- `POST /auth/register`：注册
- `GET /novels`：小说列表
- `GET /novels/{id}`：小说详情
- `GET /novels/search`：小说搜索
- `GET /recommendation/popular`：热门推荐
- `GET /recommendation/tags`：标签推荐
- `GET /recommendation/collaborative`：协同过滤推荐
- `GET /recommendation/semantic`：语义分析推荐
- `GET /recommendation/hybrid`：混合推荐

## 上传范围说明

仓库只保留运行项目所需的核心代码、轻量数据库初始化脚本、UML 源文件和项目说明。以下内容不会上传：

- Maven 构建产物、依赖 jar、日志和本地测试数据
- 本机私有配置、微信小程序私有配置、环境变量文件
- 爬虫工作目录、封面大图、答辩 PPT/PDF、论文资料和临时调试脚本

## 安全说明

请不要把数据库密码、JWT secret、DashScope API key 等敏感信息提交到仓库。若敏感密钥曾经出现在本地文件中，建议在对应平台轮换或禁用。

## License

Copyright (c) 2026 Saiki0918. All rights reserved.

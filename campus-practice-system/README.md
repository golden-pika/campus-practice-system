# 校园实践管理系统 - 后端

## 📋 项目简介

校园实践管理系统的后端项目，基于 Spring Boot 4.0.3 + MyBatis-Plus 开发。

## 🛠️ 技术栈

- **框架**：Spring Boot 4.0.3
- **ORM**：MyBatis-Plus 3.5.8
- **数据库**：MySQL 8.0
- **安全认证**：Spring Security + JWT
- **接口文档**：Knife4j 4.5.0
- **JDK版本**：Java 21

## 📁 项目结构

```
src/main/java/com/hnkj/campuspracticesystem/
├── CampusPracticeSystemApplication.java  # 启动类
├── common/                                # 公共类
├── config/                                # 配置类
│   ├── SecurityConfig.java               # 安全配置
│   ├── Knife4jConfig.java                # API文档配置
│   ├── MybatisPlusConfig.java            # MyBatis-Plus配置
│   └── DatabaseInitializer.java          # 数据库初始化
├── controller/                            # 控制器层
├── service/                               # 业务逻辑层
│   └── impl/                             # 业务实现类
├── mapper/                                # 数据访问层
├── entity/                                # 实体类
├── dto/                                   # 数据传输对象
├── filter/                                # 过滤器
├── handler/                               # 异常处理
└── util/                                  # 工具类
    └── JwtUtil.java                      # JWT工具类
```

## 🚀 快速开始

### 前置条件

- JDK 21+
- Maven 3.8+
- MySQL 8.0+

### 1. 数据库配置

创建数据库：

```sql
CREATE DATABASE campus_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

修改 `src/main/resources/application.yml` 中的数据库配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_db
    username: root
    password: 123456
```

### 2. 启动服务

```bash
mvn spring-boot:run
```

服务将在 http://localhost:8080 启动

### 3. API文档

访问 http://localhost:8080/doc.html 查看接口文档

## 📡 主要接口

### 用户认证
- `POST /login` - 用户登录
- `POST /register` - 用户注册

### 项目管理
- `GET /project/list` - 获取项目列表
- `POST /project/publish` - 发布项目
- `PUT /project/close` - 关闭项目

### 申请管理
- `POST /application/apply` - 学生报名
- `POST /application/audit` - 审核报名

### 学分管理
- `POST /credit/apply` - 申请学分
- `GET /credit/list` - 获取学分记录

## 🔐 安全配置

- JWT认证：使用JWT令牌进行身份验证
- 权限控制：基于角色的访问控制
- 密码加密：使用BCrypt加密存储

## 📝 说明

本项目为毕业设计后端部分，对应论文"第5章 系统实现"。

系统启动时会自动初始化数据库表结构并插入测试数据。

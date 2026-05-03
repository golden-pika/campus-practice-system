# 校企协同的校园实践项目管理系统

## 📋 项目简介

这是一个基于Web的校园实践管理系统，采用前后端分离架构，旨在提高校园实践管理的效率，促进校企合作交流。

### 🎯 核心功能

- **用户认证系统（学生/企业/管理员）三方角色
- **项目发布与管理
- **学生报名与审核
- **项目进度跟踪与成果管理
- **学分申请与评价
- **在线消息沟通

---

## 🛠️ 技术栈

### 后端技术
- **框架**：Spring Boot 4.0.3
- **ORM**：MyBatis-Plus 3.5.8
- **数据库**：MySQL 8.0
- **安全认证**：Spring Security + JWT
- **接口文档**：Knife4j 4.5.0
- **JDK版本**：Java 21

### 前端技术
- **框架**：Vue 3.5.30
- **UI组件库**：Element Plus 2.13.6
- **构建工具**：Vite 7.3.1
- **HTTP客户端**：Axios 1.13.6
- **路由管理**：Vue Router 5.0.3

---

## 📁 项目结构

```
campus-practice-system/
├── campus-practice-system/      # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/hnkj/campuspracticesystem/
│   │   │   │   ├── controller/      # 控制器层
│   │   │   │   ├── service/         # 业务逻辑层
│   │   │   │   ├── mapper/          # 数据访问层
│   │   │   │   ├── entity/          # 实体类
│   │   │   │   ├── config/          # 配置类
│   │   │   │   └── util/            # 工具类
│   │   │   └── resources/
│   │   │       └── application.yml    # 配置文件
│   └── pom.xml
│
└── campus-web/                   # 前端项目
    ├── src/
    │   ├── api/                 # API接口
    │   ├── views/               # 页面组件
    │   ├── router/              # 路由配置
    │   ├── components/          # 公共组件
    │   └── utils/               # 工具类
    └── package.json
    └── vite.config.js
```

---

## 🚀 快速开始

### 前置条件

- JDK 21+
- Node.js 20.19+
- MySQL 8.0+
- Maven 3.8+

### 1. 数据库配置

创建数据库并执行初始化SQL：

```sql
CREATE DATABASE campus_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

修改后端配置文件 `campus-practice-system/src/main/resources/application.yml 中的数据库配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_db
    username: root
    password: 123456
```

### 2. 启动后端服务

```bash
cd campus-practice-system
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

API文档地址：http://localhost:8080/doc.html

### 3. 启动前端服务

```bash
cd campus-web
npm install
npm run dev
```

前端服务将在 http://localhost:5173 启动

---

## 📱 用户指南

### 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 学生 | student1 | 123456 |
| 企业 | enterprise1 | 123456 |
| 管理员 | admin | admin123 |

### 学生用户操作流程

1. **学生端**：
   - 登录系统
   - 浏览项目列表
   - 报名参与项目
   - 管理进度更新
   - 申请实践学分

2. **企业端**：
   - 登录系统
   - 发布项目信息
   - 审核学生报名
   - 查看学生评价

3. **管理端**：
   - 审核项目内容
   - 管理系统用户
   - 审核学分申请

---

## 📖 相关文档

- [系统需求分析](docs/需求分析.md)
- [系统设计](docs/系统设计.md)
- [数据库设计](docs/数据库设计.md)
- [API文档](http://localhost:8080/doc.html)

---

## 📝 毕业论文关联

本项目为毕业设计"校企协同的校园实践项目管理系统的实现部分，对应论文：

- **论文章节**：
  - 第3章：需求分析
  - 第4章：系统设计
  - 第5章：系统实现
  - 第6章：系统测试

---

## 📄 许可证

本项目仅供学习交流使用。

---

## 👥 作者

毕业设计项目

---

## 📞 联系方式

如有问题，请联系项目作者。

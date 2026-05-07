# 📚 高校图书馆管理系统

> **智慧化图书馆管理解决方案** —— 为高校图书馆提供一站式图书管理、借阅流转与用户服务平台，提升馆藏资源利用率与读者服务体验。

---

## 🛠 技术栈

- **Frontend**: Vue 3 + Vite + Element Plus + TailwindCSS + Pinia
- **Backend**: Spring Boot 2.7 + MyBatis-Plus + JWT
- **Database**: MySQL 8.0
- **Infrastructure**: Docker + Nginx

---

## 🚀 启动指南 (How to Run)

1. 确保 Docker Desktop 已启动。
2. 在本项目源码目录的上一级执行构建：
   ```bash
   docker build -t library-management-3996 .
   ```
3. 启动容器：
   ```bash
   docker run --rm -p 3000:3000 -p 8000:8000 -p 3306:3306 library-management-3996
   ```
4. 访问前端：http://localhost:3000

---

## 🔗 服务地址 (Services)

| 服务     | 地址                    | 说明                              |
| :------- | :---------------------- | :-------------------------------- |
| Frontend | http://localhost:3000   | 前端页面                          |
| Backend  | http://localhost:8000   | 后端 API                          |
| Database | localhost:3306          | MySQL 兼容数据库 (root / root / library) |

---

## 🧪 测试账号

| 角色       | 用户名     | 密码     |
| :--------- | :--------- | :------- |
| 管理员     | admin      | 123456   |
| 普通用户   | zhangsan   | 123456   |
| 普通用户   | lisi       | 123456   |

---

## 🏗️ 系统架构

```mermaid
graph LR
    User[用户浏览器] --> Nginx[Nginx :3000]
    Nginx -->|静态资源| VueDist[Vue 前端]
    Nginx -->|/api/*| SpringBoot[Spring Boot :8000]
    SpringBoot --> MyBatisPlus[MyBatis-Plus ORM]
    MyBatisPlus --> MySQL[(MySQL :3306)]
    SpringBoot --> JWT[JWT 认证]
```

---

## 💾 数据库设计

```mermaid
erDiagram
    users ||--o{ borrow_records : "借阅"
    books ||--o{ borrow_records : "被借阅"

    users {
        bigint id PK
        varchar username UK
        varchar password
        varchar nickname
        varchar email
        varchar phone
        varchar role "ADMIN/USER"
        tinyint status "0禁用/1启用"
        datetime created_at
    }

    books {
        bigint id PK
        varchar isbn
        varchar title
        varchar author
        varchar publisher
        varchar category
        text description
        int total_count
        int available_count
        varchar location
        tinyint status "0下架/1上架"
        datetime created_at
    }

    borrow_records {
        bigint id PK
        bigint user_id FK
        bigint book_id FK
        datetime borrow_date
        datetime due_date
        datetime return_date
        varchar status "BORROWED/RETURNED"
        datetime created_at
    }
```

---

## 📷 核心功能

### 1. 用户登录与注册
- 现代化登录界面，支持用户名密码登录
- 新用户注册，自动分配普通用户角色
- JWT Token 无状态认证，Token 过期自动跳转登录

### 2. 仪表盘
- 实时统计：图书总量、在架数量、借出数量、今日借阅
- 快捷操作入口
- 当前借阅概览

### 3. 图书检索
- 支持按书名、作者、ISBN 模糊搜索
- 分类筛选
- 图书详情查看
- 一键借阅（自动校验库存、借阅上限）

### 4. 图书管理（管理员）
- 图书 CRUD（增删改查）
- ISBN 唯一性校验
- 库存管理与状态控制（上架/下架）

### 5. 用户管理（管理员）
- 用户列表与搜索
- 角色切换（管理员禁止修改自身角色与状态）
- 账号启用/禁用
- 删除用户前检查关联借阅数据

### 6. 借阅管理（管理员）
- 全局借阅记录查看
- 按状态、关键词筛选
- 管理员代归还操作

### 7. 我的借阅
- 个人借阅历史查看
- 逾期状态高亮提醒
- 自助归还

### 8. 个人中心
- 个人资料编辑（昵称、邮箱、手机号）
- 邮箱/手机号格式校验（空值可提交，填写则验证）
- 修改密码（原密码验证）

---

## 📁 项目结构

```
repo/
├── README.md                    # 项目说明文档
├── db/
│   └── init.sql                 # 数据库初始化脚本（含演示数据）
├── backend/                     # Spring Boot 后端
│   ├── pom.xml
│   ├── settings.xml             # Maven 阿里云镜像配置
│   └── src/main/java/com/library/
│       ├── LibraryApplication.java
│       ├── config/              # 配置类（MyBatis-Plus, WebMvc）
│       ├── controller/          # REST 控制器
│       ├── dto/                 # 数据传输对象
│       ├── entity/              # 实体类
│       ├── exception/           # 全局异常处理
│       ├── init/                # 数据初始化（密码修复）
│       ├── interceptor/         # JWT 拦截器
│       ├── mapper/              # MyBatis-Plus Mapper
│       ├── service/             # 业务逻辑层
│       └── util/                # 工具类（JWT, Password, Result）
└── frontend/                    # Vue 3 前端
    ├── package.json
    └── src/
        ├── main.js              # 应用入口
        ├── router/              # 路由配置（含守卫）
        ├── stores/              # Pinia 状态管理
        ├── utils/               # Axios 请求封装
        └── views/               # 页面组件
            ├── Login.vue        # 登录
            ├── Register.vue     # 注册
            ├── Layout.vue       # 主布局
            ├── Dashboard.vue    # 仪表盘
            ├── BookList.vue     # 图书检索
            ├── BookManagement.vue   # 图书管理
            ├── UserManagement.vue   # 用户管理
            ├── BorrowManagement.vue # 借阅管理
            ├── BorrowHistory.vue    # 我的借阅
            └── PersonalCenter.vue   # 个人中心
```

---

## 🔧 专业工程实践

### 1. 日志系统
- 使用 SLF4J + Logback 标准日志框架
- 按模块输出结构化日志，包含时间戳、级别、模块信息
- 关键操作（登录、借阅、归还、删除）均有日志记录

### 2. 错误处理
- 全局异常处理器 `GlobalExceptionHandler` 统一捕获异常
- 业务异常 `BusinessException` 返回友好提示
- 前端 Axios 拦截器统一处理错误，2秒去重防重复弹窗
- 401 自动跳转登录，403 友好提示无权限

### 3. 数据校验
- 后端：`@Valid` + `javax.validation` 注解校验
- 前端：Element Plus 表单校验 + 自定义校验器
- 邮箱/手机号：空值可提交，填写则严格格式校验

### 4. 接口设计
- RESTful 风格 API
- 统一响应格式 `{code, message, data}`
- JWT 无状态认证，Bearer Token 方案

### 5. 生产级特性清单

| 维度             | 状态 | 说明                                     |
| :--------------- | :--: | :--------------------------------------- |
| 响应式布局       |  ✅  | TailwindCSS 响应式适配                   |
| 数据持久化       |  ✅  | 数据库目录支持 Docker Volume 持久化      |
| 模块化架构       |  ✅  | Controller-Service-Mapper 三层架构       |
| 权限控制         |  ✅  | 基于角色的路由守卫与接口鉴权             |
| 数据一致性       |  ✅  | 事务管理 + 乐观更新                      |
| 中文支持         |  ✅  | 全链路 UTF-8 编码配置                    |
| 容器化部署       |  ✅  | 单 Dockerfile 一键启动                   |
| 初始数据填充     |  ✅  | 自动填充 20+ 本图书与借阅记录            |

---

## 🐳 Docker 镜像源配置

### 构建优化
- Maven 使用 `settings.xml` 中的阿里云镜像加速
- npm 使用淘宝镜像源
- 前端构建使用 `npm ci`
- 外层 Dockerfile 使用多阶段构建，最终镜像内统一启动前端静态站点、后端 API 和数据库

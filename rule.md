# 模型生成规则 (Rule.md)

本文件定义了在生成代码、构建项目和编写文档时必须遵守的严格规则。所有生成内容必须符合以下标准。

---

## 1. 跨平台项目判断规则

- 如果是跨平台项目，需要自行判断后续所有规则的适用部分
- 核心依据：根据用户需求来判断
- **跨平台项目前端**：**不使用 Docker**
- **跨平台项目后端**：
  - 有独立后端 → 使用 Docker
  - 没有独立后端 → 前后端都完全不用 Docker

## 2. 脚手架与版本规范

- 确认好脚手架
- 确认好版本
- **最好使用 CLI 版本构建项目**，以免版本依赖互相冲突

---

## 3. 项目交付细则

### 3.1 项目运行与验证

- 项目需要能够实际运行和验证
- 需要提供明确的启动或运行方式说明
- 需要能够在不修改核心代码的前提下完成启动或运行
- 需要实际运行结果与最后交付的说明基本一致

### 3.2 项目主题要求

- 项目不能偏离 Prompt 主题
- 交付内容需要围绕 Prompt 所描述的业务目标或使用场景展开
- 实现内容要与 Prompt 主题强相关
- 不能擅自替换、弱化或忽略 Prompt 中的核心问题定义

### 3.3 功能完整性

- 需要保证 Prompt 功能实现的完整性
- 一定要完整覆盖 Prompt 中明确提出的核心需求
- 要实现 Prompt 中明确列出的所有核心功能点

### 3.4 项目形态要求

- 项目需要具备从 0 到 1 的基本交付形态，而非仅提供局部功能、示意性实现或片段式代码
- 不能以 mock/hardcode 形式替代真实逻辑但未作说明的情况
- 需要提供完整的项目结构，而非零散代码或单文件示例
- 需要提供基本的项目说明（如 README 或等效文档）

### 3.5 工程结构与模块划分

- 项目在当前问题规模下需要采用合理的工程结构与模块划分
- 项目结构要清晰，模块职责需要相对明确
- 项目不能存在在单一文件下进行代码堆叠的情况
- 项目需要体现出基本的可维护性与可扩展性意识

### 3.6 专业工程实践水准

- 项目在工程细节与整体形态上需要体现出专业工程实践水准
- 包括但不限于：错误处理、日志、校验、接口设计
- 项目需要具备真实产品或服务应有的功能组织形态

### 3.7 美观度（仅限全栈题目）

- 项目视觉/交互需要贴合场景，且设计美观

---

## 4. Docker 交付标准

### 4.1 端口映射规范

- 前端默认映射到宿主机 **3000**
- 后端映射到 **8000**
- MySQL 映射到 **3306**

### 4.2 零依赖原则

- **严禁**要求 QA 在本地安装 Node, Python, Java
- 所有依赖必须打入镜像

### 4.3 数据持久化

- 数据库请使用 Docker Volume
- 确保重启容器数据不丢

---

## 5. 📝 文档规范 (README.md)

`README.md` 必须包含：技术栈、启动指南、服务地址、测试账号、系统架构图、数据库设计、核心功能说明、项目结构、专业工程实践。

---

## 6. 🐳 Docker 镜像源配置

- **Maven**: 阿里云镜像加速（`settings.xml`）
- **npm**: 淘宝镜像加速 `https://registry.npmmirror.com`
- **npm ci**: 必须使用 `npm ci` 代替 `npm install`，需要 `package-lock.json`
- **多阶段构建**: 减小最终镜像体积

---

## 7. 错误处理规范

- 单一错误提示，同一错误只显示一个提示
- 消息去重（2秒内），使用 Element Plus `grouping: true`
- 业务错误标记 `_isBusinessError = true`
- 后端统一响应格式 `{code, message, data}`
- **禁止** `alert()`、`confirm()`、`prompt()` 原生弹窗

---

## 8. 数据库配置一致性

- Dockerfile 中的数据库名
- application.yml 的 jdbc:mysql://.../数据库名
- init.sql 的 USE 数据库名
- 三者必须完全一致

---

## 9. 管理员角色限制

- 管理员禁止切换自己的角色
- 管理员不能把自己的状态改为禁用
- 删除前检查关联数据

---

## 10. 邮箱和手机号验证

- 空值时可以提交
- 填写后需要格式验证
- 格式正确才可提交

---

## 11. 高校图书馆管理系统项目避坑总结

### 11.1 Vue 3 + Element Plus + TailwindCSS 共存

- `@tailwind` 指令在 IDE 中会显示 "Unknown at rule" 警告，这是 IDE lint 误报，不影响构建
- TailwindCSS 的 utility class 可能与 Element Plus 默认样式冲突，需在 `style.css` 中适当覆盖
- Element Plus 的中文本地化导入路径为 `element-plus/dist/locale/zh-cn.mjs`（ESM 格式）

### 11.2 MyBatis-Plus 动态 SQL 注解写法

- 在 `@Select` 注解中使用 `<script>` 标签包裹可实现动态 SQL
- Java 字符串中的双引号需要转义：`status != \"\"` → 实际为 `status != ""`
- `IPage<T>` 接口方法返回值始终声明为接口类型，不要写死为 `Page<T>`

### 11.3 BCrypt 密码哈希兼容性

- init.sql 中不要直接写 BCrypt 哈希值，不同库版本可能不兼容
- 使用 `DataInitializer` 在应用启动时用当前运行时的 BCrypt 实现重新加密密码
- 这保证测试账号（admin/123456）始终能正确登录

### 11.4 JDBC characterEncoding 陷阱

- JDBC URL 中 `characterEncoding` 必须写 `UTF-8`，不能写 `utf8mb4`
- MySQL 驱动会自动将 `UTF-8` 映射为 `utf8mb4`
- 写 `utf8mb4` 会导致 Java 程序启动失败

### 11.5 单容器数据库连接

- 单 Dockerfile 环境下后端通过 `127.0.0.1:3306` 连接同容器内数据库
- `application.yml` 保持默认配置，容器启动时通过环境变量覆盖数据源 URL
- 启动脚本需要先等待数据库就绪，再导入 init.sql 并启动后端服务

### 11.6 Nginx 反向代理 SPA 路由

- Vue Router history 模式需要 `try_files $uri $uri/ /index.html` 兜底
- API 代理路径 `/api/` 末尾的斜杠很重要，确保路径正确传递
- 启用 gzip 压缩提升前端资源加载速度

### 11.7 Pinia 状态与 localStorage 同步

- 登录成功后同时更新 Pinia store 和 localStorage
- 修改个人资料后调用 `updateLocalUser()` 同步更新 store 和 localStorage
- 页面刷新时从 localStorage 恢复用户状态

### 11.8 Axios 拦截器错误处理

- 响应拦截器中区分 401（跳转登录）和其他错误码
- 使用 Set + setTimeout 实现 2 秒消息去重，避免快速点击导致重复弹窗
- `catch` 块保持空或只做 loading 状态重置，拦截器已统一处理错误

### 11.9 MyBatis-Plus 未使用的配置项

- `logic-delete-field` 配置只在实体类有对应字段时才生效
- 如果实体类没有 `deleted` 字段，应移除该配置避免混淆
- 全局配置中只保留实际使用的选项（如 `id-type: auto`）

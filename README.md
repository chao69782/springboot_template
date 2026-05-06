# SpringBoot Template

基于 Spring Boot 3.5 + JDK 21 的现代化权限管理系统脚手架。

## 📖 项目简介

SpringBoot Template 是一个基于 Spring Boot 3.5.9 和 JDK 21 开发的前后端分离权限管理系统后端脚手架。它集成了完整的用户、角色、菜单权限管理功能，支持 JWT 认证、RSA 加密登录、微信小程序登录、请求限流、操作日志、数据权限等企业级功能。

## 🛠 技术栈

| 类别 | 技术 | 版本 | 说明 |
| --- | --- | --- | --- |
| **核心框架** | Spring Boot | 3.5.9 | 基础应用框架 |
| **开发环境** | JDK | 21 | Java 开发工具包 |
| **持久层** | MyBatis-Plus | 3.5.12 | ORM 框架增强工具 |
| **数据库连接池** | Druid | 1.2.24 | 阿里巴巴数据库连接池 |
| **数据库** | MySQL | 8.0+ | 关系型数据库 |
| **缓存** | Redis | 6.0+ | 内存数据存储 |
| **安全框架** | Spring Security | 6.x | 安全认证与授权 |
| **Token 认证** | Java-JWT | 4.4.0 | JWT 生成与解析 |
| **API 文档** | Knife4j (OpenAPI 3) | 4.4.0 | 增强版 Swagger UI |
| **工具类库** | Hutool | 5.8.22 | Java 工具包 |
| **JSON 处理** | FastJSON2 | 2.0.61 | 高性能 JSON 库 |
| **对象映射** | dozer | 5.5.1 | Java Bean 映射工具 |
| **Excel 处理** | EasyExcel | 3.1.1 | Excel 导入导出 |
| **验证码** | EasyCaptcha | 1.6.2 | 图形验证码 |
| **代码简化** | Lombok | 1.18.38 | 消除样板代码 |

## ✨ 主要功能

### 🛡️ 认证授权
- **多方式登录**：支持账号密码登录（RSA 加密传输）、微信小程序 Code 登录。
- **JWT 认证**：无状态认证，支持 Token 自动刷新和过期处理。
- **RBAC 权限**：基于角色的访问控制，支持菜单级和按钮级权限。
- **数据权限**：基于 MyBatis-Plus 插件实现的数据范围控制（DataScope）。

### ⚙️ 系统管理
- **用户管理**：用户增删改查、状态管控、角色分配。
- **角色管理**：角色创建、权限分配（菜单/按钮）。
- **菜单管理**：动态路由配置、树形菜单结构。
- **部门管理**：(如有相关代码可添加，目前看结构主要是 Role/User/Menu)
- **操作日志**：基于 AOP 的全局操作日志记录（`@Log` 注解）。

### 🔧 基础设施
- **API 文档**：集成 Knife4j，提供在线接口文档调试（`/doc.html`）。
- **参数校验**：集成 JSR-303 (Hibernate Validator)，支持统一参数校验。
- **异常处理**：全局异常捕获（`GlobalExceptionHandler`），统一响应格式（`ApiRest`）。
- **文件服务**：支持文件上传下载功能。
- **限流保护**：基于 Redis 的自定义注解限流（`@RequestLimit`）。
- **验证码**：图形验证码生成与校验。

## 📂 项目结构

```
com.chao
├── ability              # 公共能力组件
│   ├── anno            # 自定义注解 (Log, RequestLimit)
│   ├── aspect          # AOP 切面 (LogAspect, RequestLimitAspect)
│   ├── encrypt         # 加密服务 (RSA)
│   ├── jwt             # JWT 工具类
│   ├── mybatis         # MyBatis 扩展 (DataScope, AutoFill)
│   └── redis           # Redis 服务封装
├── api                 # 统一 API 定义
│   ├── controller      # 基础控制器
│   ├── dto             # 公共 DTO
│   ├── enums           # 公共枚举
│   └── exception       # 全局异常处理
├── config              # 全局配置 (Security, Cors, Json, Mybatis, WebMvc)
├── modules             # 业务模块
│   ├── captcha         # 图形验证码模块
│   ├── sys             # 系统核心模块
│   │   ├── log         # 操作日志
│   │   ├── menu        # 菜单管理
│   │   ├── role        # 角色管理
│   │   └── user        # 用户管理
│   ├── third           # 第三方服务 (微信登录)
│   └── upload          # 文件上传模块
├── security            # Spring Security 安全配置
│   ├── domain          # UserDetails 实现
│   ├── filter          # JWT 过滤器
│   └── service         # UserDetailsService 实现
└── utils               # 通用工具类 (Http, BeanMapper, StringUtils...)
```

## 🚀 快速开始

### 1. 环境准备
- **JDK**: 21 或更高版本
- **Maven**: 3.8+
- **MySQL**: 8.0+
- **Redis**: 6.0+

### 2. 数据库配置
1. 创建数据库 `demo` (默认名称，可修改)。
2. 导入 `src/main/resources/sql/demo.sql` 脚本初始化表结构和数据。
3. 修改 `src/main/resources/application-dev.yml` 中的数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/demo?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

### 3. 启动项目
运行 `com.chao.DemoApplication` 主类启动项目。

### 4. 访问接口文档
启动成功后，访问 Knife4j 文档地址：
http://localhost:9527/doc.html

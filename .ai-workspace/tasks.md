# 执行计划
> 关联: spec.md v1.0, design.md v1.0

## 1. 文件变更清单

### must-change（必须创建/修改）

**后端（Spring Boot）：**

| 文件路径 | 变更类型 | 变更内容 | 关联任务 |
|----------|---------|---------|---------|
| `backend/src/main/java/.../entity/User.java` | 新增 | 用户实体类 | TASK-001 |
| `backend/src/main/java/.../repository/UserRepository.java` | 新增 | 用户数据访问层 | TASK-001 |
| `backend/src/main/java/.../dto/LoginRequest.java` | 新增 | 登录请求 DTO | TASK-002 |
| `backend/src/main/java/.../dto/LoginResponse.java` | 新增 | 登录响应 DTO | TASK-002 |
| `backend/src/main/java/.../util/JwtUtil.java` | 新增 | JWT 工具类（生成/验证） | TASK-002 |
| `backend/src/main/java/.../service/AuthService.java` | 新增 | 认证业务逻辑 | TASK-002 |
| `backend/src/main/java/.../controller/AuthController.java` | 新增 | 登录接口控制器 | TASK-002 |
| `backend/src/main/java/.../config/SecurityConfig.java` | 新增 | Spring Security 配置 | TASK-003 |
| `backend/src/main/java/.../filter/JwtAuthFilter.java` | 新增 | JWT 请求过滤器 | TASK-003 |
| `backend/src/main/resources/application.yml` | 新增 | 数据库/JWT/服务配置 | TASK-001 |
| `backend/pom.xml` | 新增 | 项目依赖配置 | TASK-001 |
| `backend/src/main/resources/db/init.sql` | 新增 | 数据库初始化 SQL | TASK-001 |

**前端（Vue3）：**

| 文件路径 | 变更类型 | 变更内容 | 关联任务 |
|----------|---------|---------|---------|
| `frontend/src/views/LoginView.vue` | 新增 | 登录页面组件 | TASK-004 |
| `frontend/src/views/HomeView.vue` | 新增 | 主页组件 | TASK-004 |
| `frontend/src/router/index.js` | 新增 | Vue Router 配置 + 路由守卫 | TASK-005 |
| `frontend/src/stores/auth.js` | 新增 | Pinia 认证状态管理 | TASK-005 |
| `frontend/src/api/auth.js` | 新增 | 登录 API 封装（axios） | TASK-004 |
| `frontend/src/utils/request.js` | 新增 | axios 实例 + 拦截器 | TASK-005 |
| `frontend/src/App.vue` | 新增 | 应用根组件 | TASK-004 |
| `frontend/vite.config.js` | 新增 | Vite 构建配置（含代理） | TASK-004 |
| `frontend/package.json` | 新增 | 前端依赖配置 | TASK-004 |

### no-change（确认不改）

无（全新项目，所有文件均需新建）

### pending（待确认）

| 文件 | 待确认原因 |
|------|----------|
| `docker-compose.yml` | 是否需要容器化部署配置 |
| `backend/src/test/...` | 单元测试文件范围待定 |

---

## 2. 任务清单

### TASK-001：初始化项目脚手架与数据库

| 字段 | 内容 |
|------|------|
| **模块** | 项目基础架构 |
| **工作目录** | `D:/aiefficiency/myProject` |
| **依赖** | 无 |
| **api_ref** | 无 |
| **test_ref** | TC-AUTH-0001（环境验证） |
| **risk_ref** | R-001 |

**Context Brief：**
> 全新项目初始化。
> 后端：使用 Spring Initializr 创建 Spring Boot 3.x 项目，添加依赖：spring-boot-starter-web、spring-boot-starter-security、spring-boot-starter-data-jpa、mysql-connector-j、jjwt、lombok。
> 数据库：创建 MySQL 数据库 `login_demo`，执行 init.sql 初始化 user 表，插入测试账号（admin/admin123，密码 BCrypt 加密）。
> 前端：使用 `npm create vue@latest` 初始化 Vue3 项目，选择 Vue Router + Pinia，安装 axios、element-plus（或 ant-design-vue）。
> 配置 `application.yml`：数据库连接、JWT secret（至少 256 位）、Token 有效期 7200 秒（2小时）。

---

### TASK-002：后端登录接口开发

| 字段 | 内容 |
|------|------|
| **模块** | 后端认证 |
| **工作目录** | `D:/aiefficiency/myProject/backend` |
| **依赖** | TASK-001 |
| **api_ref** | API-001（POST /api/auth/login） |
| **test_ref** | TC-AUTH-0001, TC-AUTH-0002, TC-AUTH-0003, TC-AUTH-0004, TC-AUTH-0005 |
| **risk_ref** | R-002, R-003 |

**Context Brief：**
> 实现 POST /api/auth/login 接口。
> 1. AuthController 接收 LoginRequest（username, password）
> 2. AuthService.login() 从数据库查询用户，BCryptPasswordEncoder.matches() 验证密码
> 3. 验证通过后，JwtUtil.generateToken() 生成 JWT（payload 包含 userId、username、exp）
> 4. 返回 LoginResponse（token、username、expiresIn）
> 5. 错误处理：用户不存在或密码错误统一返回 401，错误信息："用户名或密码错误"（不区分，防止用户枚举）

---

### TASK-003：后端 JWT 过滤器与安全配置

| 字段 | 内容 |
|------|------|
| **模块** | 后端安全 |
| **工作目录** | `D:/aiefficiency/myProject/backend` |
| **依赖** | TASK-002 |
| **api_ref** | API-003（JWT 验证逻辑） |
| **test_ref** | TC-AUTH-0006, TC-AUTH-0007, TC-AUTH-0008 |
| **risk_ref** | R-002 |

**Context Brief：**
> 实现 Spring Security 配置：
> 1. SecurityConfig：放行 /api/auth/login，其他接口需要认证；禁用 CSRF（REST API）；配置 CORS 允许前端域名
> 2. JwtAuthFilter extends OncePerRequestFilter：从 Authorization 头提取 Bearer Token，JwtUtil.validateToken() 验证，将用户信息写入 SecurityContextHolder
> 3. JwtUtil：使用 JJWT 库，generateToken/validateToken/extractClaims 方法

---

### TASK-004：前端登录页与主页开发

| 字段 | 内容 |
|------|------|
| **模块** | 前端页面 |
| **工作目录** | `D:/aiefficiency/myProject/frontend` |
| **依赖** | TASK-001 |
| **api_ref** | API-001（调用登录接口） |
| **test_ref** | TC-AUTH-0009, TC-AUTH-0010, TC-AUTH-0011, TC-AUTH-0012 |
| **risk_ref** | R-004 |

**Context Brief：**
> LoginView.vue：用户名+密码表单，点击登录调用 auth.js 的 login() 方法，成功后 router.push('/home')，失败显示错误提示。
> HomeView.vue：展示欢迎信息（从 authStore 获取用户名），提供登出按钮（调用 authStore.logout()，清除 localStorage，router.push('/login')）。
> api/auth.js：封装 axios 请求，POST /api/auth/login，返回 token 和用户信息。
> vite.config.js：配置 proxy，将 /api 代理到 http://localhost:8080。

---

### TASK-005：前端路由守卫与状态管理

| 字段 | 内容 |
|------|------|
| **模块** | 前端路由与状态 |
| **工作目录** | `D:/aiefficiency/myProject/frontend` |
| **依赖** | TASK-004 |
| **api_ref** | 无 |
| **test_ref** | TC-AUTH-0013, TC-AUTH-0014, TC-AUTH-0015, TC-AUTH-0016 |
| **risk_ref** | R-004 |

**Context Brief：**
> router/index.js：定义路由 /login（LoginView）、/home（HomeView，需要 requiresAuth meta）、/（重定向到 /home）。
> 全局前置守卫：router.beforeEach() 检查 requiresAuth，读取 localStorage 中的 token，无 token 则 next('/login')，有则 next()。
> stores/auth.js（Pinia）：state 包含 token、username；actions 包含 login()（存储 token 到 state + localStorage）、logout()（清除 state + localStorage）。
> utils/request.js：axios 实例，请求拦截器自动添加 Authorization: Bearer {token} 头，响应拦截器处理 401 自动跳转登录页。

---

## 3. 构建部署顺序

```
批次 1：基础设施
  → MySQL 数据库启动，执行 init.sql

批次 2：后端服务
  → TASK-001（项目初始化）
  → TASK-002（登录接口）
  → TASK-003（安全配置）
  → mvn spring-boot:run（端口 8080）

批次 3：前端服务
  → TASK-001（项目初始化）
  → TASK-004（页面开发）
  → TASK-005（路由守卫）
  → npm run dev（端口 5173）
```

---

## 4. 回滚策略

### 代码回滚
```bash
# 全新项目，可直接删除工作目录重来
# 或 git revert 到初始提交
git log --oneline
git revert HEAD
```

### 数据回滚
```sql
-- 删除测试数据库
DROP DATABASE IF EXISTS login_demo;
```

### 特性开关
- 前端：`vite.config.js` 中 proxy 配置指向 mock server 可绕过后端
- 后端：SecurityConfig 中可临时注释 JWT 过滤器进行调试

---

## 5. Worktree 映射

| 任务 | Worktree 路径 | 分支 |
|------|-------------|------|
| TASK-001 | `D:/aiefficiency/myProject` | main |
| TASK-002 | `D:/aiefficiency/myProject/backend` | feature/login-flow |
| TASK-003 | `D:/aiefficiency/myProject/backend` | feature/login-flow |
| TASK-004 | `D:/aiefficiency/myProject/frontend` | feature/login-flow |
| TASK-005 | `D:/aiefficiency/myProject/frontend` | feature/login-flow |

---

## 6. 成功指标

| 指标 | 目标 | 度量方式 | 检查时间 |
|------|------|---------|---------|
| 登录成功率 | 100%（正确账号密码） | 手动测试 / 自动化测试 | 开发完成后 |
| 登录接口响应时间 | P99 < 500ms | 浏览器 Network 面板 | 上线前 |
| 路由守卫拦截率 | 100%（未登录访问受保护路由） | 手动测试 | 开发完成后 |
| Token 过期处理 | 过期后自动跳转登录页 | 手动测试（修改 Token 过期时间测试） | 开发完成后 |
| 密码安全存储 | 数据库中密码为 BCrypt 哈希 | 数据库查询验证 | 开发完成后 |

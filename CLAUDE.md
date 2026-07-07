# 登录跳转主页功能

> 基于 Java Spring Boot + Vue3 实现用户名密码登录认证，JWT Token 鉴权，登录后跳转主页，未登录路由守卫重定向至登录页。

## 代码工作区

代码根路径：`D:/aiefficiency/myProject`
技术栈：Java Spring Boot 3.x（后端）+ Vue3 + Vite（前端）+ MySQL（数据库）

| 仓库 | Worktree 路径 | 分支 |
|------|-------------|------|
| backend | `D:/aiefficiency/myProject/backend` | feature/login-flow |
| frontend | `D:/aiefficiency/myProject/frontend` | feature/login-flow |

## 流水线状态

- [x] 需求分析与方案设计 — `.ai-workspace/spec.md`, `.ai-workspace/design.md`
- [x] 任务规划 — `.ai-workspace/tasks.md`（已批准，5 个任务）
- [ ] 开发 — 待执行 `/develop`
- [ ] 评审 — 待执行 `/review`
- [ ] 测试 — 待执行 `/testing`

## 关键决策

- **DEC-001**：采用 Spring Security + JJWT 实现登录认证，JWT 签名算法 HS256，Secret 存环境变量
- **DEC-002**：Token 存储于 localStorage，有效期 2 小时，前端请求拦截器自动携带 Bearer Token
- **DEC-003**：Vue Router 全局前置守卫实现路由鉴权，401 响应自动跳转登录页
- **DEC-004**：Pinia 管理认证状态（token + username），登出清除 state + localStorage

## 快速开始

当前应执行：`/develop`

相关文档：
- 需求规约：`.ai-workspace/spec.md`
- 方案设计：`.ai-workspace/design.md`
- 接口契约：`.ai-workspace/contracts.md`
- 测试用例：`.ai-workspace/testcases.md`
- 任务清单：`.ai-workspace/tasks.md`
- 方案总览：`.ai-workspace/solution-design.html`

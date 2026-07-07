# 方案设计 — 登录跳转功能

> 关联: spec.md v1.0 | 创建: 2026-07-06 | 状态: approved

---

## 1. 现状分析

### 调用链路

全新项目，无现有代码。标准登录流程如下：

```
用户填写表单
  └─> POST /api/auth/login (用户名+密码)
        └─> Spring Boot Controller
              └─> UserService.authenticate()
                    └─> UserRepository.findByUsername()
                          └─> BCrypt 密码校验
                                └─> JwtUtil.generateToken()
                                      └─> 返回 { token, expiresIn }
                                            └─> Vue3 前端存储 localStorage
                                                  └─> router.push('/home')
```

未登录访问受保护路由：
```
用户访问 /home
  └─> Vue Router 全局前置守卫 (beforeEach)
        └─> 检查 localStorage.token 是否存在
              ├─> 存在 → 放行
              └─> 不存在 → router.push('/login')
```

### 问题汇总

| # | 问题 | 影响 |
|---|------|------|
| 1 | 全新项目无基础架构 | 需要从头搭建 Spring Boot + Vue3 项目 |
| 2 | JWT 密钥需妥善管理 | 密钥泄漏导致 Token 伪造风险 |
| 3 | localStorage 有 XSS 风险 | 恶意脚本可读取 Token |

---

## 2. 方案决策

### DEC-001：后端 JWT 签发方式

#### 当前问题
需要选择后端生成 JWT Token 的具体实现方案，影响安全性和可维护性。

#### 方案对比

| 维度 | 方案A：JJWT 库（保守） | 方案B：Spring Security + JJWT（进取） |
|------|----------------------|--------------------------------------|
| 确定性 | 5 — 成熟稳定，广泛使用 | 4 — 功能完善，学习曲线稍高 |
| 可控性 | 5 — 手动控制全流程 | 3 — Spring Security 自动拦截，需理解框架行为 |
| 可逆性 | 4 — 替换成本低 | 3 — Spring Security 配置耦合度高 |
| 运维友好 | 4 — 逻辑清晰，易排查 | 4 — Spring Security 日志丰富 |
| 生态兼容 | 5 — 纯手动集成，无侵入 | 5 — Spring 官方生态 |
| **总分** | **23** | **19** |

**选定方案：方案A — JJWT 库手动实现**

**选定理由：**
1. 全新项目需求简单（仅登录+主页跳转），Spring Security 引入过度复杂
2. 手动实现 Filter/拦截器，逻辑透明，便于调试
3. JJWT 是 Java 社区最广泛使用的 JWT 库

**排除方案B理由：** Spring Security 配置项多，对简单场景引入额外复杂度

#### 实施代码

**改造前（空项目）：**
```java
// 无任何认证逻辑
```

**改造后：**
```java
// JwtUtil.java
@Component
public class JwtUtil {
    @Value("${jwt.secret}")
    private String secret;
    
    private static final long EXPIRATION = 7200000L; // 2小时

    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(SignatureAlgorithm.HS256, secret)
                .compact();
    }

    public String extractUsername(String token) {
        return Jwts.parser().setSigningKey(secret)
                .parseClaimsJws(token).getBody().getSubject();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(secret).parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

// AuthController.java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        // 验证用户名密码，返回 JWT
    }
}
```

#### 自审核
- [x] 改动点有回退路径（删除 JWT 相关类即可）
- [x] 未引入不必要复杂性（仅 JJWT 依赖）
- [x] 运行环境已确认（Spring Boot 3.x + Java 17+）
- [x] 无多服务部署顺序问题（单体应用）
- [x] 无 SQL 数据变更（用户表初始化脚本单独处理）
- [x] 接口向后兼容（新项目无历史接口）
- [x] 密码校验使用 BCrypt，并发安全

---

### DEC-002：前端路由守卫实现方式

#### 当前问题
Vue3 中实现路由保护有多种方式，需要选择可维护性最佳的方案。

#### 方案对比

| 维度 | 方案A：全局 beforeEach 守卫（保守） | 方案B：路由 meta + Pinia 状态管理（进取） |
|------|-----------------------------------|----------------------------------------|
| 确定性 | 5 — Vue Router 官方推荐方式 | 4 — Pinia 需额外配置 |
| 可控性 | 5 — 逻辑集中在一处 | 3 — 逻辑分散在 store 和 router |
| 可逆性 | 5 — 一个文件，可随时删除 | 3 — Pinia store 耦合业务逻辑 |
| 运维友好 | 5 — 单点调试 | 4 — 需理解 Pinia 响应式 |
| 生态兼容 | 5 — 无额外依赖 | 4 — 需引入 Pinia |
| **总分** | **25** | **18** |

**选定方案：方案A — 全局 beforeEach 守卫**

**选定理由：**
1. 需求简单，全局守卫一个函数完成所有鉴权逻辑
2. 无额外依赖，代码量少
3. Vue Router 官方文档主推方案

**排除方案B理由：** Pinia 适合复杂状态管理场景，当前需求不需要

#### 实施代码

**改造前（空项目）：**
```js
// 无路由守卫
```

**改造后：**
```js
// router/index.js
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', component: () => import('@/views/LoginView.vue'), meta: { requiresAuth: false } },
  { path: '/home', component: () => import('@/views/HomeView.vue'), meta: { requiresAuth: true } },
  { path: '/', redirect: '/login' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
```

---

## 3. 数据变更

### 初始化 SQL（用户表）

```sql
-- 创建用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT 'BCrypt加密密码',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 插入测试用户（密码: admin123）
INSERT INTO `sys_user` (`username`, `password`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6ggy');
```

### 回滚 DDL
```sql
DROP TABLE IF EXISTS `sys_user`;
```

---

## 4. 可观测性

### 日志记录
```java
// 登录成功/失败均记录日志
log.info("用户 {} 登录成功", username);
log.warn("用户 {} 登录失败，密码错误", username);
```

### 监控指标
| 指标 | 说明 | 告警阈值 |
|------|------|---------|
| login_success_total | 登录成功次数 | - |
| login_failure_total | 登录失败次数 | 5分钟内 >10次 → 可疑暴力破解 |
| login_latency_ms | 登录接口响应时间 | P99 > 500ms |

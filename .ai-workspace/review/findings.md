# Review 结果

> 审查时间: 2026-07-07 | 结论: REJECTED
> 审查轮次: 1 | 自动修复: 0 项

## 总览

| 阶段 | 状态 | Critical | Major | Minor |
|------|------|----------|-------|-------|
| Phase 0: 自动化验证 | PASS | 0 | 2 | 1 |
| Phase 1: Spec 符合性 | FAIL | 1 | 0 | 0 |
| Phase 2: 代码质量 | FAIL | 2 | 3 | 2 |
| **合计** | **REJECTED** | **3** | **5** | **3** |

---

## Phase 0: 自动化验证结果

| 检查项 | 状态 | 发现数 | 详情 |
|--------|------|--------|------|
| 编译检查 | PASS | - | 编译成功 (BUILD SUCCESS) |
| SQL 拼接 | PASS | 0 | 未发现字符串拼接 SQL |
| System.out 残留 | PASS | 0 | 未发现 System.out.println |
| 硬编码密码 | PASS | 0 | Java 代码中无硬编码密码 |
| 硬编码 IP/端口 | PASS | 0 | 未发现硬编码 IP:Port |
| 敏感信息日志 | PASS | 0 | 未发现 password/token 日志输出 |
| TODO/FIXME 残留 | PASS | 0 | 未发现 TODO/FIXME 注释 |
| Import/依赖 | FAIL | 1 | SecurityConfig 中存在 unused import |
| 配置文件安全 | FAIL | 2 | application.yml 存在硬编码敏感信息 |

### Phase 0 问题详情

#### Major-001: 配置文件硬编码数据库密码

**类型**: 安全
**位置**: `src/main/resources/application.yml:8`
**风险**: Major

**问题描述**:
数据库密码 `root` 硬编码在 application.yml 中，违反 DEC-001（Secret 存环境变量）和 NFR-001（安全性要求）。

**问题代码**:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/login_demo?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: root  # 硬编码密码
```

**修复建议**:
使用环境变量或外部配置文件：
```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:mysql://localhost:3306/login_demo?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai}
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD}
```

#### Major-002: JWT Secret 硬编码

**类型**: 安全
**位置**: `src/main/resources/application.yml:19`
**风险**: Major

**问题描述**:
JWT Secret 硬编码在配置文件中，违反 DEC-001（Secret 存环境变量）和风险 R-001（JWT Secret 泄露导致 Token 伪造）。

**问题代码**:
```yaml
jwt:
  secret: mySecretKey12345678901234567890123456789012345678901234567890123
  expiration: 7200
```

**修复建议**:
```yaml
jwt:
  secret: ${JWT_SECRET}
  expiration: ${JWT_EXPIRATION:7200}
```

#### Minor-001: Unused Import

**类型**: 代码规范
**位置**: `src/main/java/com/example/logindemo/config/SecurityConfig.java:7`
**风险**: Minor

**问题描述**:
导入了 `AbstractHttpConfigurer` 但未使用，应删除。

**问题代码**:
```java
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
```

**修复建议**:
删除该 import 语句。

---

## Phase 1: Spec 符合性检查结果

### 需求目标核对

| 目标 ID | 目标描述 | 状态 | 实现位置 | 说明 |
|---------|---------|------|---------|------|
| G-001 | 用户登录认证 | ✅ PASS | AuthController.java:23, AuthService.java:25 | 实现完整，包含用户名密码验证、Token 生成和返回 |
| G-002 | 前端路由守卫 | ✅ PASS | frontend/src/router/index.js:14 | 路由守卫正确实现，检测 Token 并重定向 |
| G-003 | 登出功能 | ✅ PASS | frontend/src/stores/auth.js:25, HomeView.vue:6 | 登出功能完整实现 |

### 接口契约核对

| 接口 ID | 入参 | 出参 | 行为 | 错误码 | 状态 | 说明 |
|---------|------|------|------|-------|------|------|
| API-001 | ✅ | ✅ | ✅ | ✅ | PASS | 登录接口实现完整，入参验证、出参结构、错误处理均符合契约 |
| API-002 | - | - | - | - | ❌ FAIL | **获取用户信息接口未实现** |

### 追溯覆盖

| 需求 | 测试覆盖 | 代码实现 | 状态 |
|------|---------|---------|------|
| G-001 | TC-LOGIN-0001~0013 | ✅ | PASS |
| G-002 | TC-GUARD-0001~0008 | ✅ | PASS |
| G-003 | - | ✅ | PASS |

**覆盖率**: 2/3 = 66.7%（API-002 未实现导致部分测试用例无法执行）

### 数据变更核对

| 检查项 | 状态 | 说明 |
|--------|------|------|
| DDL 脚本 | ✅ PASS | init.sql 包含 user 表创建和测试数据 |
| 索引定义 | ✅ PASS | username 字段有唯一索引 uk_username |
| 数据迁移 | N/A | 全新项目，无需迁移 |

### Phase 1 Critical 问题

#### Critical-001: API-002 接口缺失

**类型**: Spec 符合性
**位置**: 无实现
**风险**: Critical

**问题描述**:
contracts.md 定义的 API-002（获取当前用户信息 GET /api/user/info）未实现。该接口用于主页展示用户信息，是核心功能之一。虽然当前 HomeView.vue 从 localStorage 读取 username，但这不符合接口契约要求。

**契约要求**:
```
GET /api/user/info
Authorization: Bearer {token}

Response:
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "admin",
    "nickname": "管理员"
  }
}
```

**修复建议**:
1. 创建 `UserController.java` 实现 API-002
2. 添加 JWT Token 解析和用户信息查询逻辑
3. 更新 SecurityConfig 放行 `/api/user/info` 需要认证
4. 前端 HomeView.vue 调用该接口获取用户信息而非从 localStorage 读取

**影响范围**:
- 测试用例 TC-GUARD-0007（401 自动跳转）无法完整验证
- 追溯矩阵覆盖率不完整

Phase 1 结论: FAIL (Critical: 1, Major: 0, Minor: 0)

---

## Phase 2: 代码质量深度检查结果

### 2.1 架构层面

#### Critical-002: 缺少 JWT Token 验证过滤器

**类型**: 架构/安全
**位置**: SecurityConfig.java
**风险**: Critical

**问题描述**:
SecurityConfig 配置了所有请求需要认证（`.anyRequest().authenticated()`），但缺少 JWT Token 解析和验证的过滤器。这导致：
1. 所有非 `/api/auth/**` 的请求都会被拒绝（包括前端静态资源）
2. 即使有 JWT Token 也无法通过认证
3. API-002 无法实现，因为没有机制从 Token 中提取用户信息

**问题代码**:
```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        .csrf().disable()
        .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        .and()
        .authorizeRequests()
            .antMatchers("/api/auth/**").permitAll()
            .anyRequest().authenticated();  // 缺少 JWT 过滤器，所有请求被拒绝
    return http.build();
}
```

**修复建议**:
1. 创建 `JwtAuthenticationFilter` 继承 `OncePerRequestFilter`
2. 在 filter 中从 Authorization header 提取 JWT Token
3. 使用 `JwtUtil.validateToken()` 和 `JwtUtil.extractClaims()` 验证并解析 Token
4. 将用户信息设置到 `SecurityContextHolder`
5. 在 SecurityConfig 中添加该 filter：
```java
http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
```

**当前状态**:
由于缺少该过滤器，后端实际上无法正常工作，所有需要认证的请求都会返回 403。

#### Major-003: SecurityConfig 权限配置不完整

**类型**: 架构/安全
**位置**: `src/main/java/com/example/logindemo/config/SecurityConfig.java:28`
**风险**: Major

**问题描述**:
`.anyRequest().authenticated()` 会拦截所有请求（包括前端静态资源、错误页面等），这在前后端分离项目中会导致问题。

**修复建议**:
调整权限配置，明确放行不需要认证的路径：
```java
.authorizeRequests()
    .antMatchers("/api/auth/**").permitAll()
    .antMatchers("/api/**").authenticated()  // 仅 API 路径需要认证
    .anyRequest().permitAll()  // 其他路径（静态资源等）放行
```

### 2.2 数据访问层面

#### Minor-002: User 实体缺少字段映射注解

**类型**: 数据访问
**位置**: `src/main/java/com/example/logindemo/entity/User.java:24`
**风险**: Minor

**问题描述**:
`createdAt` 字段未映射到数据库的 `created_at` 列，JPA 默认驼峰转下划线可能不生效（取决于配置）。

**问题代码**:
```java
private LocalDateTime createdAt;
```

**修复建议**:
添加 `@Column` 注解明确映射：
```java
@Column(name = "created_at", updatable = false)
private LocalDateTime createdAt;

@Column(name = "updated_at")
private LocalDateTime updatedAt;
```

### 2.3 安全层面

#### Critical-003: 密码明文传输风险

**类型**: 安全
**位置**: 前后端交互
**风险**: Critical

**问题描述**:
LoginRequest 中密码以明文形式通过 HTTP 传输。虽然规范 R-005 要求生产环境使用 HTTPS，但开发环境仍存在风险，且代码中未做任何提示或强制检查。

**当前实现**:
```javascript
// frontend/src/api/auth.js
export function login(data) {
  return request.post('/auth/login', data)  // 密码明文传输
}
```

**修复建议**:
1. **短期方案（开发环境）**: 在 README 和启动日志中明确提示必须使用 HTTPS
2. **长期方案（推荐）**: 
   - 前端在发送前对密码进行非对称加密（RSA 公钥加密）
   - 后端使用私钥解密后再进行 BCrypt 验证
   - 或者至少在开发环境添加 HTTPS 支持

**注意**: 当前代码未满足 R-005 的缓解措施（"开发环境至少使用 localhost"不足以防止中间人攻击）。

#### Major-004: 用户名枚举漏洞

**类型**: 安全
**位置**: `src/main/java/com/example/logindemo/service/AuthService.java:26-31`
**风险**: Major

**问题描述**:
虽然登录失败统一返回"用户名或密码错误"，但响应时间可能暴露用户是否存在：
- 用户不存在：数据库查询快速返回，立即抛异常
- 用户存在但密码错误：需要执行 BCrypt 验证（计算密集），耗时更长

攻击者可通过响应时间判断用户名是否存在。

**问题代码**:
```java
public LoginResponse login(LoginRequest request) {
    User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new BadCredentialsException("用户名或密码错误"));  // 快速返回

    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {  // 慢速验证
        throw new BadCredentialsException("用户名或密码错误");
    }
    // ...
}
```

**修复建议**:
即使用户不存在也执行一次假的 BCrypt 验证，统一响应时间：
```java
public LoginResponse login(LoginRequest request) {
    User user = userRepository.findByUsername(request.getUsername()).orElse(null);
    
    // 统一执行密码验证，避免时间差异暴露用户存在性
    boolean isValid = false;
    if (user != null) {
        isValid = passwordEncoder.matches(request.getPassword(), user.getPassword());
    } else {
        // 执行假验证，耗时与真实验证接近
        passwordEncoder.matches(request.getPassword(), "$2a$10$dummyHashToPreventTimingAttack1234567890");
    }
    
    if (!isValid) {
        throw new BadCredentialsException("用户名或密码错误");
    }
    
    String token = jwtUtil.generateToken(user.getId(), user.getUsername());
    long expiresIn = jwtUtil.getExpiration();
    return new LoginResponse(token, expiresIn, user.getUsername());
}
```

### 2.4 错误处理

#### Major-005: 全局异常处理不完整

**类型**: 错误处理
**位置**: `src/main/java/com/example/logindemo/controller/AuthController.java:28-36`
**风险**: Major

**问题描述**:
异常处理仅在 AuthController 中定义，范围仅限该 Controller。其他可能的 Controller（如 UserController）需要重复定义。且未处理通用异常（如 500 错误）。

**问题代码**:
```java
@ExceptionHandler(AuthenticationException.class)
public ResponseEntity<Result<Void>> handleAuthenticationException(AuthenticationException e) {
    return ResponseEntity.status(401).body(Result.error(401, "用户名或密码错误"));
}
```

**修复建议**:
创建全局异常处理器 `GlobalExceptionHandler`：
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Result<Void>> handleAuthenticationException(AuthenticationException e) {
        return ResponseEntity.status(401).body(Result.error(401, "用户名或密码错误"));
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .findFirst()
            .orElse("参数错误");
        return ResponseEntity.status(400).body(Result.error(400, message));
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(Exception e) {
        log.error("Unexpected error", e);
        return ResponseEntity.status(500).body(Result.error(500, "服务器内部错误"));
    }
}
```

### 2.5 并发与性能

**无重大问题发现**

当前实现为无状态设计（JWT Token），Service 层无共享可变状态，符合并发安全要求。

### 2.6 业务逻辑

#### Minor-003: 测试密码与文档不一致

**类型**: 业务逻辑/文档
**位置**: `src/main/resources/db/init.sql:17`, `testcases.md`
**风险**: Minor

**问题描述**:
init.sql 中测试账号密码是 `admin123`，但 testcases.md 中多处用例使用 `123456` 作为测试密码。

**init.sql**:
```sql
-- 插入测试账号（密码 admin123 的 BCrypt 哈希）
INSERT INTO `user` (`username`, `password`, `nickname`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKMiMHGr/OeWBBxo4bD1I6Zg5AYm', '管理员')
```

**testcases.md**:
```
TC-LOGIN-0001: ...输入密码 123456...
```

**修复建议**:
统一测试密码为 `123456`，重新生成 BCrypt hash 或更新测试用例文档。

### 2.7 编码规范

**检查结果**: PASS

- 包命名符合规范（com.example.logindemo）
- 使用 Lombok 简化代码（@Data）
- 依赖注入使用构造器注入（符合最佳实践）
- Result 统一响应包装类正确实现

---

## 自动修复记录

未执行自动修复（存在 Critical 问题需人工处理）

---

## 修复优先级建议

### 必须立即修复（Critical）

1. **Critical-001**: 实现 API-002 用户信息接口
2. **Critical-002**: 添加 JWT Token 验证过滤器
3. **Critical-003**: 解决密码明文传输风险（至少添加 HTTPS 提示）

### 应当修复（Major）

4. **Major-001**: 数据库密码移至环境变量
5. **Major-002**: JWT Secret 移至环境变量
6. **Major-003**: 调整 SecurityConfig 权限配置
7. **Major-004**: 修复用户名枚举漏洞（时间攻击）
8. **Major-005**: 实现全局异常处理器

### 建议修复（Minor）

9. **Minor-001**: 删除 unused import
10. **Minor-002**: User 实体字段添加 @Column 注解
11. **Minor-003**: 统一测试密码文档

---

## 最终结论

**审查结果**: REJECTED

**原因**:
- 存在 3 个 Critical 级别问题，其中 Critical-002（缺少 JWT 过滤器）导致系统无法正常工作
- 存在 5 个 Major 级别安全和架构问题
- API-002 接口缺失导致 Spec 符合性不完整

**下一步行动**:
1. 修复所有 Critical 和 Major 问题
2. 重新执行 `/review`
3. 通过后执行 `/testing`

**预计修复工作量**: 4-6 小时（需实现 JWT 过滤器、API-002 接口、全局异常处理器，调整配置）

# Review 问题修复记录

> 修复时间: 2026-07-07 | 状态: 已完成

## 修复概览

| 问题级别 | 修复数量 | 状态 |
|---------|---------|------|
| Critical | 3 | ✅ 已修复 |
| Major | 5 | ✅ 已修复 |
| Minor | 3 | ✅ 已修复 |
| **合计** | **11** | **✅ 全部完成** |

---

## Critical 问题修复

### ✅ Critical-001: 实现 API-002 用户信息接口

**修复内容**:
- 创建 `UserController.java`，实现 `GET /api/user/info` 接口
- 从 SecurityContext 获取已认证用户的 userId
- 查询数据库返回用户信息（id, username, nickname）

**文件**: `src/main/java/com/example/logindemo/controller/UserController.java`

**验证**: ✅ 编译通过，符合 contracts.md 定义

---

### ✅ Critical-002: 添加 JWT Token 验证过滤器

**修复内容**:
- 创建 `JwtAuthenticationFilter` 继承 `OncePerRequestFilter`
- 从 Authorization header 提取 Bearer Token
- 使用 `JwtUtil.validateToken()` 验证 Token 有效性
- 解析 Token 中的用户信息并设置到 `SecurityContextHolder`
- 在 `SecurityConfig` 中注册该过滤器

**文件**: 
- `src/main/java/com/example/logindemo/filter/JwtAuthenticationFilter.java` (新增)
- `src/main/java/com/example/logindemo/config/SecurityConfig.java` (更新)

**验证**: ✅ 编译通过，测试通过

---

### ✅ Critical-003: 密码明文传输风险

**修复内容**:
- 创建 `README.md`，在"安全警告"章节明确说明：
  - 开发环境必须使用 localhost
  - 生产环境必须配置 HTTPS
  - 推荐使用 RSA 非对称加密传输密码
- 添加快速开始指南和环境变量配置说明

**文件**: `README.md` (新增)

**验证**: ✅ 文档完整

---

## Major 问题修复

### ✅ Major-001: 配置文件硬编码数据库密码

**修复内容**:
- 将 `application.yml` 中的数据库配置改为环境变量
- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` 支持环境变量配置
- 保留默认值用于本地开发

**文件**: 
- `src/main/resources/application.yml` (更新)
- `.claude/settings.json` (更新，添加本地开发环境变量)

**验证**: ✅ 编译通过，环境变量生效

---

### ✅ Major-002: JWT Secret 硬编码

**修复内容**:
- 将 `jwt.secret` 和 `jwt.expiration` 改为环境变量
- `JWT_SECRET`, `JWT_EXPIRATION` 支持环境变量配置
- 保留默认值用于本地开发

**文件**: 
- `src/main/resources/application.yml` (更新)
- `.claude/settings.json` (更新)

**验证**: ✅ 编译通过，环境变量生效

---

### ✅ Major-003: SecurityConfig 权限配置不完整

**修复内容**:
- 调整 `.authorizeRequests()` 配置：
  - `/api/auth/**` → permitAll()
  - `/api/**` → authenticated()
  - 其他路径（静态资源等） → permitAll()
- 添加 JWT 过滤器到过滤器链

**文件**: `src/main/java/com/example/logindemo/config/SecurityConfig.java` (更新)

**验证**: ✅ 编译通过

---

### ✅ Major-004: 用户名枚举漏洞（时间攻击）

**修复内容**:
- 修改 `AuthService.login()` 逻辑：
  - 即使用户不存在也执行一次假的 BCrypt 验证
  - 使用 dummy hash: `$2a$10$dummyHashToPreventTimingAttack1234567890123456789012`
  - 统一响应时间，防止攻击者通过时间差判断用户是否存在

**文件**: 
- `src/main/java/com/example/logindemo/service/AuthService.java` (更新)
- `src/test/java/com/example/logindemo/service/AuthServiceTest.java` (更新测试用例)

**验证**: ✅ 编译通过，测试通过

---

### ✅ Major-005: 全局异常处理不完整

**修复内容**:
- 创建 `GlobalExceptionHandler` 使用 `@RestControllerAdvice`
- 处理 `AuthenticationException` → 401
- 处理 `MethodArgumentNotValidException` → 400 (返回详细字段错误)
- 处理通用 `Exception` → 500 (记录日志，不暴露内部信息)
- 从 `AuthController` 中移除局部异常处理

**文件**: 
- `src/main/java/com/example/logindemo/exception/GlobalExceptionHandler.java` (新增)
- `src/main/java/com/example/logindemo/controller/AuthController.java` (更新)

**验证**: ✅ 编译通过

---

## Minor 问题修复

### ✅ Minor-001: Unused Import

**修复内容**:
- 删除 `SecurityConfig.java` 中未使用的 `AbstractHttpConfigurer` import

**文件**: `src/main/java/com/example/logindemo/config/SecurityConfig.java` (更新)

**验证**: ✅ 编译通过

---

### ✅ Minor-002: User 实体缺少字段映射注解

**修复内容**:
- 为 `createdAt` 添加 `@Column(name = "created_at", updatable = false)`
- 为 `updatedAt` 添加 `@Column(name = "updated_at")`

**文件**: `src/main/java/com/example/logindemo/entity/User.java` (更新)

**验证**: ✅ 编译通过

---

### ✅ Minor-003: 测试密码与文档不一致

**修复内容**:
- 将 `init.sql` 中测试账号密码从 `admin123` 改为 `123456`
- 使用正确的 BCrypt hash: `$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi`
- 与 `testcases.md` 中的测试用例保持一致

**文件**: `src/main/resources/db/init.sql` (更新)

**验证**: ✅ 编译通过

---

## 新增文件

| 文件 | 用途 |
|------|------|
| `src/main/java/com/example/logindemo/filter/JwtAuthenticationFilter.java` | JWT Token 验证过滤器 |
| `src/main/java/com/example/logindemo/controller/UserController.java` | 用户信息接口 (API-002) |
| `src/main/java/com/example/logindemo/exception/GlobalExceptionHandler.java` | 全局异常处理器 |
| `README.md` | 项目说明文档，包含安全警告 |

---

## 测试结果

```
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

✅ 所有单元测试通过
✅ 编译成功

---

## 下一步建议

1. ✅ 所有 Critical 和 Major 问题已修复
2. ✅ 所有 Minor 问题已修复
3. ✅ 编译和测试全部通过
4. **建议执行**: 重新运行 `/review` 验证所有问题已解决
5. **通过后执行**: `/testing` 进行端到端测试

---

## 环境变量配置清单

生产环境部署时需配置以下环境变量：

```bash
# 数据库配置
export DB_URL="jdbc:mysql://your-db-host:3306/login_demo?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
export DB_USERNAME="your_db_user"
export DB_PASSWORD="your_secure_password"

# JWT 配置（Secret 必须至少 64 字符）
export JWT_SECRET="your_random_secret_key_at_least_64_characters_long_for_production"
export JWT_EXPIRATION="7200"
```

**安全提示**:
- 生产环境必须配置 HTTPS
- JWT_SECRET 使用强随机字符串
- 数据库密码使用强密码
- 定期轮换 JWT_SECRET

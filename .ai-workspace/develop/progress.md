# 开发进度

更新时间: 2026-07-06

## 总览
- 总任务: 5
- 已完成: 5 / 5（代码完成，后端编译待验证）
- 当前批次: 全部完成
- API 传播: N/A

## 任务状态
| ID | 标题 | 状态 | Teammate | 编译 | 自验 | 完成时间 |
|----|------|------|----------|------|------|---------|
| TASK-001 | 初始化项目脚手架与数据库 | ✅ 完成 | Teammate-1 | N/A | PASS | 2026-07-06 |
| TASK-002 | 后端登录接口开发 | ⚠️ 代码完成，编译待验证 | Teammate-2 | ❌ 缺 Maven | - | - |
| TASK-003 | 后端JWT过滤器与安全配置 | ✅ 代码完成（含 SecurityConfig） | Teammate-2 | ❌ 缺 Maven | - | - |
| TASK-004 | 前端登录页与主页开发 | ✅ 完成 | Teammate-3 | PASS | PASS | 2026-07-06 |
| TASK-005 | 前端路由守卫与状态管理 | ✅ 完成 | Teammate-4 | PASS | PASS | 2026-07-06 |

## 变更文件汇总（已暂存）
| 文件 | 操作 | 任务 |
|------|------|------|
| backend/pom.xml | 新增（Spring Boot 2.7.18 + Java 8） | TASK-001 |
| backend/src/main/java/.../LoginDemoApplication.java | 新增 | TASK-001 |
| backend/src/main/resources/application.yml | 新增 | TASK-001 |
| backend/src/main/resources/db/init.sql | 新增 | TASK-001 |
| backend/src/main/java/.../entity/User.java | 新增 | TASK-002 |
| backend/src/main/java/.../repository/UserRepository.java | 新增 | TASK-002 |
| backend/src/main/java/.../dto/LoginRequest.java | 新增 | TASK-002 |
| backend/src/main/java/.../dto/LoginResponse.java | 新增 | TASK-002 |
| backend/src/main/java/.../dto/Result.java | 新增 | TASK-002 |
| backend/src/main/java/.../util/JwtUtil.java | 新增 | TASK-002 |
| backend/src/main/java/.../service/AuthService.java | 新增 | TASK-002 |
| backend/src/main/java/.../controller/AuthController.java | 新增 | TASK-002 |
| backend/src/main/java/.../config/SecurityConfig.java | 新增 | TASK-003 |
| backend/src/test/.../util/JwtUtilTest.java | 新增 | TASK-002 |
| backend/src/test/.../service/AuthServiceTest.java | 新增 | TASK-002 |
| frontend/index.html | 新增 | TASK-001 |
| frontend/package.json | 新增 | TASK-001 |
| frontend/vite.config.js | 新增 | TASK-001 |
| frontend/src/main.js | 新增 | TASK-001 |
| frontend/src/App.vue | 新增 | TASK-004 |
| frontend/src/api/auth.js | 新增 | TASK-004 |
| frontend/src/utils/request.js | 新增 | TASK-004/005 |
| frontend/src/views/LoginView.vue | 新增 | TASK-004/005 |
| frontend/src/views/HomeView.vue | 新增 | TASK-004/005 |
| frontend/src/router/index.js | 新增 | TASK-004/005 |
| frontend/src/stores/auth.js | 新增 | TASK-005 |

## 阻塞项
- **Maven 未安装**：后端无法执行 `mvn compile` 和 `mvn test`。需要安装 Maven 后手动执行验证。

## 发现的问题与经验
- Spring Boot 3.x 需要 Java 17+，环境只有 Java 8，已降级至 Spring Boot 2.7.18
- MySQL connector 包名在 Spring Boot 3.x 中改为 `com.mysql:mysql-connector-j`，2.7.x 中为 `mysql:mysql-connector-java`，已修正

# 接口契约
> 关联: spec.md v1.0

## API-001 用户登录

- **服务名**: AuthController
- **方法**: POST /api/auth/login
- **描述**: 用户名+密码登录，验证通过后返回 JWT Token

### 入参

| 字段 | 类型 | 必填 | 校验规则 |
|------|------|------|---------|
| username | String | 是 | 非空，长度 4-50 |
| password | String | 是 | 非空，长度 6-100 |

### 出参

| 字段 | 类型 | 说明 |
|------|------|------|
| code | Integer | 状态码，200=成功 |
| message | String | 提示信息 |
| data.token | String | JWT Token |
| data.expiresIn | Integer | 过期时间（秒），固定 7200 |
| data.username | String | 用户名 |

### 错误码

| 错误码 | 含义 | 触发条件 |
|--------|------|---------|
| 200 | 成功 | 认证通过 |
| 400 | 参数错误 | 用户名或密码为空/格式不符 |
| 401 | 认证失败 | 用户名不存在或密码错误 |
| 500 | 服务器错误 | 内部异常 |

### 请求示例

```json
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}
```

### 响应示例（成功）

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "expiresIn": 7200,
    "username": "admin"
  }
}
```

### 响应示例（失败）

```json
{
  "code": 401,
  "message": "用户名或密码错误",
  "data": null
}
```

### 幂等性说明
- 登录接口非幂等，每次调用生成新 Token
- 旧 Token 在过期前仍有效（无主动失效机制，v1.0 不实现登出）

---

## API-002 获取当前用户信息

- **服务名**: UserController
- **方法**: GET /api/user/info
- **描述**: 获取已登录用户信息，用于主页展示；需携带有效 JWT Token

### 入参（Header）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| Authorization | String | 是 | Bearer {token} |

### 出参

| 字段 | 类型 | 说明 |
|------|------|------|
| code | Integer | 状态码 |
| message | String | 提示信息 |
| data.id | Long | 用户 ID |
| data.username | String | 用户名 |
| data.nickname | String | 显示名称 |

### 错误码

| 错误码 | 含义 | 触发条件 |
|--------|------|---------|
| 200 | 成功 | Token 有效 |
| 401 | 未授权 | Token 缺失或无效或已过期 |
| 500 | 服务器错误 | 内部异常 |

### 请求示例

```
GET /api/user/info
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

### 响应示例

```json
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

### 幂等性说明
- 查询接口，幂等
- Token 过期返回 401，前端路由守卫捕获后重定向至登录页

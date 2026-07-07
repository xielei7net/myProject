# 登录跳转主页功能

基于 Java Spring Boot + Vue3 实现用户名密码登录认证，JWT Token 鉴权。

## 前置要求

- Java 8+
- Maven 3.6+
- MySQL 5.7+
- Node.js 16+

## 快速开始

### 1. 数据库初始化

```bash
mysql -u root -p < src/main/resources/db/init.sql
```

测试账号：
- 用户名: `admin`
- 密码: `123456`

### 2. 配置环境变量

后端需要以下环境变量（也可使用默认值）：

```bash
export DB_URL="jdbc:mysql://localhost:3306/login_demo?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
export DB_USERNAME="root"
export DB_PASSWORD="your_password"
export JWT_SECRET="your_secret_key_at_least_64_characters_long"
export JWT_EXPIRATION="7200"
```

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端运行在 http://localhost:8080

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端运行在 http://localhost:5173

## ⚠️ 安全警告

**开发环境**：
- 密码通过 HTTP 明文传输，仅用于本地开发
- 必须使用 `localhost` 或 `127.0.0.1` 访问，禁止使用局域网 IP

**生产环境**：
- **必须配置 HTTPS**，否则密码会被中间人攻击窃取
- 更新 JWT_SECRET 为强随机字符串（至少 64 字符）
- 更新数据库密码为强密码
- 建议前端增加 RSA 非对称加密传输密码

## API 接口

### 登录
```
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}
```

### 获取用户信息
```
GET /api/user/info
Authorization: Bearer {token}
```

## 技术栈

- **后端**: Spring Boot 2.7.18, Spring Security, JWT, JPA, MySQL
- **前端**: Vue 3, Vite, Element Plus, Pinia, Vue Router
- **认证**: JWT Token (HS256), BCrypt 密码加密

## 项目结构

```
backend/
├── src/main/java/com/example/logindemo/
│   ├── config/          # Spring Security 配置
│   ├── controller/      # REST API 控制器
│   ├── dto/             # 数据传输对象
│   ├── entity/          # JPA 实体
│   ├── exception/       # 全局异常处理
│   ├── filter/          # JWT 认证过滤器
│   ├── repository/      # 数据访问层
│   ├── service/         # 业务逻辑层
│   └── util/            # JWT 工具类
└── src/main/resources/
    ├── application.yml  # 应用配置
    └── db/init.sql      # 数据库初始化脚本

frontend/
├── src/
│   ├── api/             # API 请求封装
│   ├── router/          # 路由配置（含路由守卫）
│   ├── stores/          # Pinia 状态管理
│   ├── utils/           # 工具函数（Axios 拦截器）
│   └── views/           # 页面组件
└── vite.config.js       # Vite 配置
```

## 安全特性

- ✅ JWT Token 认证，有效期 2 小时
- ✅ 密码使用 BCrypt 加密存储（strength=10）
- ✅ 防止用户名枚举攻击（统一响应时间）
- ✅ 全局异常处理，不暴露系统信息
- ✅ Token 自动刷新机制（401 自动跳转登录）
- ✅ 前端路由守卫，未登录自动重定向
- ⚠️ 生产环境必须启用 HTTPS

## License

MIT

# 无人机飞行计划管理系统

基于角色的无人机飞行计划全生命周期管理平台，支持飞行计划申请、空域校验、审批流转、实时监控与智能告警。

项目地址为：https://gitee.com/zhouzibo513/uav-flight-plan-system

## 功能概览

| 角色       | 功能模块                                                     |
| ---------- | ------------------------------------------------------------ |
| **操作员** | 飞行计划创建、草稿管理、空域冲突检测、个人计划查询           |
| **审批员** | 待审批列表、风险评估、审批决策（通过/驳回/退回）、流程跟踪   |
| **监控员** | 实时遥测监控、飞行轨迹可视化、告警记录管理、历史回放         |
| **管理员** | 用户管理、角色权限配置、禁飞区管理、系统配置、操作日志、数据备份 |

## 技术栈

### 后端

| 技术              | 版本           | 说明               |
| ----------------- | -------------- | ------------------ |
| Java              | 25             | 运行环境           |
| Spring Boot       | 3.5.14         | 核心框架           |
| MyBatis           | 3.0.5          | ORM 持久层         |
| MySQL             | 8.0+           | 关系型数据库       |
| Redis             | 6.0+ (Lettuce) | 缓存与分布式锁     |
| RabbitMQ          | 3.8+           | 消息队列           |
| Spring Security   | —              | 认证授权           |
| JWT (jjwt)        | 0.12.6         | Token 认证         |
| SpringDoc OpenAPI | 2.8.16         | API 文档 (Swagger) |
| Maven             | 3.8+           | 项目构建           |

### 前端

| 技术         | 版本   | 说明      |
| ------------ | ------ | --------- |
| Vue          | 3.5.32 | 核心框架  |
| Vite         | 8.0.10 | 构建工具  |
| Vue Router   | 5.0.6  | 路由管理  |
| Element Plus | 2.13.7 | UI 组件库 |
| Leaflet      | 1.9.4  | 地图引擎  |

### 基础设施

| 组件     | 端口 | 用途                           |
| -------- | ---- | ------------------------------ |
| MySQL    | 3307 | 关系型数据库（支持空间索引）   |
| Redis    | 6380 | 缓存服务                       |
| RabbitMQ | 5673 | 消息队列（状态通知、告警推送） |

## 项目结构

```
uav-flight-plan-system/
├── backend/
│   └── uav-flight-plan-system/       # Spring Boot 后端
│       ├── pom.xml                   # Maven 配置
│       ├── mvnw / mvnw.cmd           # Maven Wrapper
│       └── src/main/
│           ├── java/com/nuaa/uav/fpm/
│           │   ├── controller/       # REST 控制器
│           │   ├── service/          # 业务逻辑层
│           │   ├── mapper/           # MyBatis Mapper 接口
│           │   ├── entity/           # 数据库实体
│           │   ├── dto/              # 数据传输对象
│           │   ├── config/           # Spring 配置类
│           │   ├── security/         # 安全组件
│           │   ├── filter/           # JWT 过滤器
│           │   ├── simulation/       # 飞行仿真引擎
│           │   └── util/             # 工具类
│           └── resources/
│               ├── application.yml   # 主配置文件
│               ├── db/               # SQL 初始化脚本
│               └── mapper/           # MyBatis XML 映射
├── frontend/                         # Vue 3 + Vite 前端
│   ├── vite.config.js                # Vite 配置（含 API 代理）
│   └── src/
│       ├── router/index.js           # 路由配置（含角色守卫）
│       ├── api/                      # API 请求模块
│       ├── utils/                    # 工具函数（Token、请求封装）
│       ├── views/                    # 页面组件（按角色分目录）
│       └── assets/styles/            # 样式文件
├── test_api.ps1                      # API 测试脚本
├── test_traj.ps1                     # 轨迹接口测试脚本
└── DEVELOPMENT_GUIDE.md              # 开发手册
```

## 快速开始

### 前置条件

- JDK 25
- Maven 3.8+
- Node.js 20+
- MySQL 8.0+
- Redis 6.0+
- RabbitMQ 3.8+

### 1. 初始化数据库

```bash
# 创建数据库
mysql -u root -p -P 3307 -e "CREATE DATABASE IF NOT EXISTS fpm_uav_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 执行初始化脚本
mysql -u root -p -P 3307 fpm_uav_system < backend/uav-flight-plan-system/src/main/resources/db/init.sql
mysql -u root -p -P 3307 fpm_uav_system < backend/uav-flight-plan-system/src/main/resources/db/init_roles.sql
```

初始化后将创建 18 张表，并预置 4 个测试用户：

| 用户名     | 密码     | 角色   |
| ---------- | -------- | ------ |
| `operator` | `123456` | 操作员 |
| `approver` | `123456` | 审批员 |
| `monitor`  | `123456` | 监控员 |
| `admin`    | `123456` | 管理员 |

### 2. 配置与启动中间件

确保 MySQL (3307)、Redis (6380)、RabbitMQ (5673) 已启动，并根据实际环境修改后端配置文件 `application.yml` 中的连接参数。

### 3. 启动后端

```bash
cd backend/uav-flight-plan-system
./mvnw spring-boot:run
```

后端启动后访问：

- API 服务：`http://localhost:8080`
- Swagger 文档：`http://localhost:8080/swagger-ui.html`

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

浏览器打开 `http://localhost:5173`，使用上述测试账号登录。

### 5. 测试验证

```powershell
# 测试认证与基础 API
.\test_api.ps1

# 测试轨迹与监控 API
.\test_traj.ps1
```

### 6.管控区文档

```
管控区_1716126390533.kml
限飞区_1716126385466.kml
```

两个文件为2024年大疆公开数据文档，程序提供了接口以供导入，可用于测试程序。

## 配置说明

核心配置文件为 [application.yml](backend/uav-flight-plan-system/src/main/resources/application.yml)，主要配置项：

```yaml
server:
  port: 8080

spring:
  datasource:          # MySQL 连接
  data.redis:          # Redis 连接（端口 6380）
  rabbitmq:            # RabbitMQ 连接（端口 5673）

jwt:
  secret: your-secret-key     # JWT 签名密钥
  expiration: 86400000        # Token 有效期（毫秒），默认 24 小时

aliyun.oss:            # 阿里云 OSS 对象存储（可选）
```

> 首次部署请务必修改数据库密码、JWT Secret 等默认安全配置。

## 文档

- [开发手册](DEVELOPMENT_GUIDE.md) — 环境搭建、数据库配置、代码规范、常见问题
- [Swagger API 文档](http://localhost:8080/swagger-ui.html) — 在线接口文档（后端启动后可访问）

## 许可证

本项目基于 [MIT License](LICENSE) 开源。

---

**作者**：软件开发小组第7组  
**年份**：2026

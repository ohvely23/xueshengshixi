# 学生实习管理系统

一个基于 SpringBoot + Vue3 的学生实习管理系统，采用 RBAC 权限管理模式，支持四种角色（管理员、学生、导师、企业负责人）的完整业务流程。

## 📋 项目简介

本系统旨在为高校、学生、导师和企业提供一个完整的实习管理平台，涵盖从岗位发布、简历投递、面试录用、实习管理到最终评价的全流程。

### 核心功能

- **RBAC权限管理**：基于角色的访问控制，四种角色权限分明
- **用户认证**：JWT Token认证，首次登录强制修改密码
- **岗位管理**：企业发布岗位，学生浏览投递
- **求职流程**：简历投递、企业审核、面试通知、录用反馈
- **实习管理**：导师制定计划、学生提交周报、企业导师评价
- **评价系统**：多维度评价（导师评学生、学生评导师、企业评学生、学生评企业）
- **新闻资讯**：导师发布招聘推荐和实习指导
- **操作日志**：管理员查看系统所有操作记录

## 🏗️ 技术架构

### 后端技术栈

- **Spring Boot 2.7.14**：核心框架
- **Spring Security**：安全认证
- **MyBatis Plus 3.5.3**：持久层框架
- **MySQL 8.0**：数据库
- **JWT**：Token生成和验证
- **FastJSON**：JSON处理
- **Lombok**：简化代码

### 前端技术栈

- **Vue 3.3**：渐进式JavaScript框架
- **Vite 4.4**：构建工具
- **Element Plus 2.3**：UI组件库
- **Vue Router 4.2**：路由管理
- **Pinia 2.1**：状态管理
- **Axios**：HTTP客户端
- **Sass**：CSS预处理器

## 📁 项目结构

```
xueshengshixi/
├── backend/                          # 后端项目
│   ├── src/main/java/com/xuesheng/shixi/
│   │   ├── ShixiApplication.java    # 主启动类
│   │   ├── config/                  # 配置类
│   │   │   ├── SecurityConfig.java  # Security配置
│   │   │   ├── CorsConfig.java      # 跨域配置
│   │   │   └── MybatisPlusConfig.java
│   │   ├── entity/                  # 实体类
│   │   │   ├── User.java           # 用户
│   │   │   ├── Role.java           # 角色
│   │   │   ├── Permission.java     # 权限
│   │   │   ├── Student.java        # 学生
│   │   │   ├── Teacher.java        # 导师
│   │   │   ├── Company.java        # 企业
│   │   │   ├── JobPosition.java    # 岗位
│   │   │   ├── JobApplication.java # 申请
│   │   │   ├── WeeklyReport.java   # 周报
│   │   │   ├── Evaluation.java     # 评价
│   │   │   └── ...
│   │   ├── mapper/                  # Mapper接口
│   │   ├── service/                 # 服务层
│   │   │   ├── AuthService.java    # 认证服务
│   │   │   ├── UserService.java    # 用户服务
│   │   │   ├── StudentService.java
│   │   │   ├── CompanyService.java
│   │   │   └── ...
│   │   ├── controller/              # 控制器
│   │   │   ├── AuthController.java
│   │   │   ├── UserController.java
│   │   │   ├── StudentController.java
│   │   │   └── ...
│   │   ├── dto/                     # 数据传输对象
│   │   ├── security/                # 安全相关
│   │   │   ├── JwtAuthenticationFilter.java
│   │   │   └── JwtAuthenticationEntryPoint.java
│   │   ├── utils/                   # 工具类
│   │   │   ├── JwtUtils.java
│   │   │   └── PasswordUtils.java
│   │   └── common/                  # 通用类
│   │       ├── Result.java
│   │       └── PageResult.java
│   ├── src/main/resources/
│   │   ├── application.yml          # 配置文件
│   │   └── mapper/                  # MyBatis XML
│   └── pom.xml                      # Maven配置
│
├── frontend/                         # 前端项目
│   ├── src/
│   │   ├── api/                     # API接口
│   │   │   ├── auth.js
│   │   │   ├── user.js
│   │   │   ├── position.js
│   │   │   └── application.js
│   │   ├── components/              # 公共组件
│   │   ├── layouts/                 # 布局组件
│   │   │   └── MainLayout.vue
│   │   ├── router/                  # 路由配置
│   │   │   └── index.js
│   │   ├── stores/                  # 状态管理
│   │   │   └── user.js
│   │   ├── styles/                  # 全局样式
│   │   │   └── index.scss
│   │   ├── utils/                   # 工具函数
│   │   │   └── request.js
│   │   ├── views/                   # 页面组件
│   │   │   ├── Login.vue
│   │   │   ├── Dashboard.vue
│   │   │   ├── student/             # 学生模块
│   │   │   ├── teacher/             # 导师模块
│   │   │   ├── company/             # 企业模块
│   │   │   └── admin/               # 管理员模块
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── vite.config.js               # Vite配置
│   └── package.json
│
├── init.sql                          # 数据库初始化脚本
└── README.md                         # 项目说明文档
```

## 🚀 快速开始

### 1. 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+
- Node.js 16+
- npm 或 yarn

### 2. 数据库初始化

```bash
# 登录MySQL
mysql -u root -p

# 执行初始化脚本
source init.sql
```

### 3. 后端启动

```bash
cd backend

# Maven构建
mvn clean install

# 启动应用
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080/api` 启动

### 4. 前端启动

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务将在 `http://localhost:3000` 启动

## 👥 默认账号

系统已初始化以下测试账号，默认密码均为：**123456**

### 管理员
- 用户名：`admin`
- 角色：系统管理员
- 权限：所有权限

### 导师
- 用户名：`teacher001` / `teacher002`
- 角色：导师
- 权限：学生管理、实习计划、新闻发布、评价管理

### 学生
- 用户名：`student001` / `student002` / `student003`
- 角色：学生
- 权限：浏览岗位、投递简历、提交周报、查看评价

### 企业负责人
- 用户名：`company001` / `company002`
- 角色：企业负责人
- 权限：企业信息管理、岗位发布、简历审核、学生评价

> ⚠️ **重要提示**：首次登录系统会提示修改密码，请及时修改默认密码！

## 📊 核心业务流程

### 1. 岗位发布与投递
1. 企业负责人在系统中发布岗位信息
2. 学生浏览岗位列表，查看企业信息和其他学生评价
3. 学生提交求职申请（可选择同时发送给导师）
4. 导师可查看学生的求职信息

### 2. 简历审核与录用
1. 企业负责人收到求职申请
2. 查看学生信息、导师评价、历史实习评价
3. 发送面试通知或拒绝申请
4. 录用学生并更新岗位状态
5. 岗位招满后自动下架

### 3. 实习管理
1. 导师为学生制定实习计划
2. 学生在实习期间提交周报
3. 企业负责人和导师查看并评价周报
4. 导师监督学生进度（超前/落后提醒）

### 4. 评价体系
1. 导师实名评价学生
2. 学生匿名评价导师
3. 企业评价实习学生
4. 学生评价实习企业

## 🔐 RBAC权限设计

系统采用基于角色的访问控制（RBAC），包含以下核心表：

- `sys_user`：用户表
- `sys_role`：角色表（ADMIN、STUDENT、TEACHER、COMPANY）
- `sys_permission`：权限表
- `sys_user_role`：用户角色关联表
- `sys_role_permission`：角色权限关联表

### 权限矩阵

| 功能模块 | 管理员 | 学生 | 导师 | 企业 |
|---------|--------|------|------|------|
| 用户管理 | ✅ | ❌ | ❌ | ❌ |
| 账号封禁 | ✅ | ❌ | ❌ | ❌ |
| 删除评价 | ✅ | ❌ | ❌ | ❌ |
| 操作日志 | ✅ | ❌ | ❌ | ❌ |
| 浏览岗位 | ✅ | ✅ | ✅ | ✅ |
| 投递简历 | ❌ | ✅ | ❌ | ❌ |
| 提交周报 | ❌ | ✅ | ❌ | ❌ |
| 评价导师 | ❌ | ✅ | ❌ | ❌ |
| 评价企业 | ❌ | ✅ | ❌ | ❌ |
| 学生管理 | ✅ | ❌ | ✅ | ❌ |
| 实习计划 | ✅ | ❌ | ✅ | ❌ |
| 发布新闻 | ✅ | ❌ | ✅ | ❌ |
| 评价学生 | ✅ | ❌ | ✅ | ✅ |
| 企业管理 | ✅ | ❌ | ❌ | ✅ |
| 岗位管理 | ✅ | ❌ | ❌ | ✅ |
| 简历审核 | ✅ | ❌ | ❌ | ✅ |
| 查看周报 | ✅ | ❌ | ✅ | ✅ |

## 🎨 UI设计特点

### 现代化设计
- 采用 Element Plus 组件库，界面美观大方
- 响应式布局，支持多种屏幕尺寸
- 渐变背景、卡片阴影、悬浮效果等现代设计元素

### 用户体验
- 流畅的页面切换动画
- 智能的表单验证提示
- 清晰的状态标识（标签颜色区分）
- 友好的操作反馈

### 色彩系统
- 主色调：#409eff（蓝色）
- 成功色：#67c23a（绿色）
- 警告色：#e6a23c（橙色）
- 危险色：#f56c6c（红色）

## 🔧 配置说明

### 后端配置（application.yml）

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/xuesheng_shixi
    username: root
    password: your-password

jwt:
  secret: xuesheng-shixi-secret-key-2024
  expiration: 86400000
```

### 前端配置（vite.config.js）

```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

## 📝 API接口文档

### 认证接口

- `POST /api/auth/login` - 用户登录
- `POST /api/auth/change-password` - 修改密码
- `POST /api/auth/reset-password/{userId}` - 重置密码（管理员）

### 用户接口

- `GET /api/users` - 获取用户列表
- `POST /api/users` - 创建用户
- `PUT /api/users/{id}` - 更新用户
- `DELETE /api/users/{id}` - 删除用户
- `PUT /api/users/{id}/ban` - 封禁/解封用户

### 岗位接口

- `GET /api/positions` - 获取岗位列表
- `POST /api/positions` - 发布岗位
- `PUT /api/positions/{id}` - 更新岗位
- `PUT /api/positions/{id}/status` - 更新岗位状态
- `DELETE /api/positions/{id}` - 删除岗位

### 申请接口

- `POST /api/applications` - 提交申请
- `PUT /api/applications/{id}/status` - 更新申请状态
- `GET /api/applications/student` - 学生的申请列表
- `GET /api/applications/company` - 企业收到的申请列表

（更多接口请查看源码）

## 🛠️ 开发计划

- [x] 基础架构搭建
- [x] RBAC权限系统
- [x] 用户认证和密码管理
- [x] 岗位管理模块
- [x] 求职申请流程
- [x] 周报管理
- [x] 评价系统
- [x] 新闻资讯
- [x] 操作日志
- [ ] 文件上传（简历、头像）
- [ ] 数据统计图表
- [ ] 移动端适配
- [ ] 单元测试

## ⚠️ 注意事项

1. **数据库配置**：请确保修改 `application.yml` 中的数据库连接信息
2. **JWT密钥**：生产环境请修改JWT密钥
3. **跨域配置**：生产环境请根据实际域名配置CORS
4. **密码安全**：系统使用BCrypt加密，首次登录必须修改密码

## 📄 许可证

本项目仅供学习交流使用。

## 👨‍💻 贡献

欢迎提交 Issue 和 Pull Request！

## 📮 联系方式

如有问题或建议，请通过以下方式联系：

- Email: support@example.com
- GitHub Issues

---

**开发时间**：2024年

**技术栈**：SpringBoot 2.7 + Vue 3 + Element Plus + MySQL 8

**系统特点**：完整的RBAC权限管理 + 业务流程完善 + 现代化UI设计


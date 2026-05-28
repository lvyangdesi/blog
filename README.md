# 📝 个人博客系统

基于 **Spring Boot + Vue 3** 的全栈博客项目，支持用户注册登录、文章发布、评论点赞、权限控制等核心功能。

## 🚀 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 4.x |
| 安全框架 | Spring Security + JWT |
| 数据库 | MySQL + JPA |
| 前端框架 | Vue 3 + Element Plus |
| 构建工具 | Maven + Vite |

## ✨ 功能列表

### 用户模块
- 注册 / 登录（JWT 认证）
- 用户信息存储

### 文章模块
- 发布文章（自动记录作者和创建时间）
- 文章列表分页展示
- 文章详情查看（阅读量 +1）
- 只能删除自己的文章（权限控制）

### 互动模块
- 发表 / 查看评论
- 点赞（防重复点赞）
- 按标题 / 作者搜索文章

### 前端界面
- 响应式设计，支持移动端
- 登录/注册卡片切换
- 文章卡片式布局
- 优雅的弹窗提示

## 🔧 快速启动

### 后端
```bash
# 1. 创建数据库 testdb
# 2. 修改 application.properties 中的数据库密码
# 3. 运行 BlogApplication.java
前端
bash
cd frontend
npm install
npx vite
访问 http://localhost:5173

📁 项目结构
text
blog/
├── src/main/java/com/example/blog/
│   ├── controller/      # 控制器层
│   ├── service/         # 业务逻辑层
│   ├── repository/      # 数据访问层
│   ├── entity/          # 实体类
│   ├── config/          # 配置类（Security、CORS）
│   ├── security/        # JWT 过滤器
│   └── util/            # 工具类（JWT、UserContext）
├── frontend/            # Vue 前端代码
└── application.properties
🎯 核心亮点
✅ 纯 JWT 认证，无 Session，适合前后端分离

✅ 过滤器自动解析 Token，业务代码无需手动处理

✅ 权限控制：用户只能删除自己的文章

✅ 防重复点赞：通过中间表记录用户点赞关系

✅ 统一异常处理 + 统一响应格式

✅ 跨域配置支持前后端分离开发

📸 效果截图
（你可以放几张运行截图）

👤 关于作者
一个热爱编程的后端学习者，15 天内从零完成此项目。
# 📚 个人知识管理系统

## ✨ 功能特性
- 🔐 **用户认证**：JWT令牌认证，支持记住登录
- 📝 **文档管理**：Markdown编辑器，实时预览，版本历史
- 🏷️ **标签系统**：多维度文档分类
- 🔍 **全文搜索**：支持标题、内容、标签搜索
- 📊 **数据统计**：文档量、字数统计
- 📱 **响应式设计**：适配PC和移动端

## 🛠️ 技术栈
**后端**：
- Spring Boot 2.7 - Web框架
- MySQL 5.7 - 数据库
- Redis - 缓存层
- JWT - 认证授权
- MyBatis - ORM框架

**前端**：
- Vue 3 - 前端框架
- Element Plus - UI组件库
- Vue Router - 路由管理
- Pinia - 状态管理
- Axios - HTTP客户端

## 🚀 快速开始
# 1. 克隆项目
git clone https://github.com/yourname/knowledge-system.git

# 2. 后端启动
cd knowledge-system-backend
mvn clean install
mvn spring-boot:run

# 3. 前端启动
cd knowledge-system-frontend
npm install
npm run dev

# 4. 访问
打开 http://localhost:5173

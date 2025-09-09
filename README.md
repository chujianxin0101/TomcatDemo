# TomcatDemo 留言板系统

一个基于 JSP + Servlet + MySQL 的留言板应用，支持会话留言和永久留言两种模式。

## 🚀 功能特性

### 核心功能
- **用户注册**：完整的用户注册系统，支持用户名、密码、昵称、邮箱
- **用户登录**：基于数据库的用户认证系统，密码SHA-256加密存储
- **会话留言**：存储在用户 session 中，每个用户独立，会话结束后消失
- **永久留言**：存储在 MySQL 数据库中，所有用户可见，永久保存
- **留言展示**：统一展示用户的会话留言和所有永久留言，按时间倒序排列
- **会话管理**：提供会话信息查看和演示功能
- **用户管理**：支持昵称显示，用户信息管理
- **响应式设计**：支持桌面和移动设备

### 技术特性
- **模块化架构**：按功能分层的包结构，符合企业级开发规范
- **应用启动初始化**：使用 ServletContextListener 在应用启动时统一初始化
- **数据库连接管理**：自定义连接池，提供连接获取、释放和监控功能
- **安全认证**：密码SHA-256加密存储，安全的用户认证
- **数据验证**：前端和后端双重数据验证，防止无效数据
- **字符编码**：全面支持 UTF-8，解决中文乱码问题
- **XSS 防护**：对用户输入进行 HTML 转义
- **现代化 UI**：使用 CSS3 渐变、动画效果
- **状态监控**：实时监控数据库连接状态和应用运行状态

## 📋 系统要求

- **Java**: JDK 1.6 或更高版本
- **Tomcat**: 7.0 或更高版本
- **MySQL**: 5.7 或更高版本
- **浏览器**: 支持 HTML5 和 CSS3 的现代浏览器

## 🛠️ 安装配置

### 1. 数据库设置

1. 确保 MySQL 服务正在运行
2. 执行数据库初始化脚本：
```bash
mysql -u root -p < database.sql
```

3. 验证数据库创建成功：
```sql
USE tomcat_demo;
SHOW TABLES;
SELECT * FROM messages;
SELECT * FROM users;
```

4. 数据库初始化完成后，系统会自动创建：
   - **messages 表**：存储永久留言
   - **users 表**：存储用户信息
   - **默认管理员账号**：admin/123456

### 2. 数据库连接配置

编辑 `src/main/com/demo/DatabaseConfig.java` 文件，修改数据库连接参数：

```java
public static final String DB_URL = "jdbc:mysql://localhost:3306/tomcat_demo?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai";
public static final String DB_USER = "your_username";
public static final String DB_PASSWORD = "your_password";
```

### 3. MySQL JDBC 驱动

确保项目中包含 MySQL JDBC 驱动 JAR 文件：
- 下载 `mysql-connector-java-8.0.x.jar`
- 放置到 `WEB-INF/lib/` 目录下

### 4. 部署到 Tomcat

1. 将项目打包为 WAR 文件或直接复制到 Tomcat webapps 目录
2. 启动 Tomcat 服务器
3. 查看 Tomcat 日志，确认应用初始化成功：
   ```
   === TomcatDemo 应用启动初始化开始 ===
   正在加载 MySQL 数据库驱动...
   ✅ MySQL 数据库驱动加载成功
   正在测试数据库连接...
   ✅ 数据库连接测试成功
   正在初始化数据库连接管理器...
   ✅ 数据库连接管理器初始化成功
   === TomcatDemo 应用启动初始化完成 ===
   ```
4. 访问 `http://localhost:8080/tomcatDemo/`

## 🎯 使用说明

### 用户系统

#### 注册新用户
1. 访问首页，点击"注册账号"
2. 填写注册信息：
   - **用户名**：3-20位，只能包含字母、数字、下划线
   - **密码**：6-50位
   - **确认密码**：必须与密码一致
   - **昵称**：可选，最多50字符
   - **邮箱**：可选，必须是有效邮箱格式
3. 点击"注册账号"完成注册
4. 注册成功后自动跳转到登录页面

#### 登录系统
- **默认管理员账号**：
  - 用户名: `admin`
  - 密码: `123456`
- **或使用您注册的账号登录**

### 发布留言

1. 登录成功后进入留言板页面
2. 选择留言类型：
   - **会话留言**: 仅在您的当前会话中保存，只有您能看到，退出登录或会话过期后消失
   - **永久留言**: 保存到数据库，所有用户都能看到，永久保存
3. 输入留言内容（最多500字符）
4. 点击"发布留言"按钮

### 查看留言

- 显示您的会话留言和所有永久留言，按时间倒序排列
- 留言显示作者、时间、类型标识（会话/永久）
- 页面顶部显示留言统计信息（我的会话留言数 | 全部永久留言数）

### 会话管理

- 点击"会话信息"按钮查看当前会话详情
- 了解会话留言的特性和生命周期
- 测试会话留言的隔离性和临时性

## 📁 项目结构 (已重构)

> **重要提示**: 项目已进行结构重构，采用标准的分层架构。详细说明请参考 [PROJECT_STRUCTURE.md](PROJECT_STRUCTURE.md)

```
src/main/
├── java/com/tomcatdemo/           # Java 源代码 (重构后的包结构)
│   ├── config/                    # 配置类
│   │   └── DatabaseConfig.java    # 数据库配置
│   ├── servlet/                   # Servlet 控制器
│   │   ├── LoginServlet.java      # 登录处理 (原 Demo1Servlet)
│   │   ├── RegisterServlet.java   # 用户注册处理
│   │   └── MessageServlet.java    # 永久留言处理
│   ├── service/                   # 业务逻辑层
│   │   └── UserService.java       # 用户服务类
│   ├── filter/                    # 过滤器
│   │   └── CharacterEncodingFilter.java # 字符编码过滤器
│   ├── listener/                  # 监听器
│   │   └── AppInitListener.java   # 应用启动初始化监听器
│   └── util/                      # 工具类
│       └── DatabaseManager.java   # 数据库连接管理器
├── resources/                     # 资源文件
└── webapp/                        # Web 资源
    ├── css/
    │   ├── style.css              # 首页样式
    │   ├── login.css              # 登录和注册页样式
    │   └── messageboard.css       # 留言板样式
    ├── index.jsp                  # 首页
    ├── login.jsp                  # 登录页
    ├── register.jsp               # 用户注册页
    ├── messageboard.jsp           # 留言板主页
    ├── db-status.jsp              # 数据库状态监控页
    ├── logout.jsp                 # 退出登录
    └── WEB-INF/
        └── web.xml                # Web应用配置
```

## 🗄️ 数据库结构

### messages 表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键，自增 |
| author | varchar(100) | 留言作者 |
| content | text | 留言内容 |
| message_type | varchar(20) | 留言类型：session/permanent |
| create_time | timestamp | 创建时间 |
| update_time | timestamp | 更新时间 |
| status | tinyint | 状态：1=正常，0=删除 |

### users 表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | int | 主键，自增 |
| username | varchar(50) | 用户名，唯一 |
| password | varchar(255) | 密码（SHA-256加密） |
| nickname | varchar(100) | 昵称 |
| email | varchar(100) | 邮箱，唯一 |
| create_time | timestamp | 创建时间 |
| last_login_time | timestamp | 最后登录时间 |
| status | tinyint | 状态：1=正常，0=禁用 |

## 🔧 故障排除

### 应用启动失败
1. **查看 Tomcat 启动日志**，确认初始化过程
2. **检查数据库驱动**：确保 `mysql-connector-java-8.0.x.jar` 在 `WEB-INF/lib/` 目录
3. **验证数据库配置**：检查 `DatabaseConfig.java` 中的连接参数
4. **访问状态监控页面**：`http://localhost:8080/tomcatDemo/db-status.jsp`

### 数据库连接问题
1. **检查 MySQL 服务**：确保 MySQL 服务正在运行
2. **验证数据库存在**：确认 `tomcat_demo` 数据库已创建
3. **检查用户权限**：确保数据库用户有访问权限
4. **测试连接**：使用数据库状态监控页面测试连接

### 中文乱码问题
1. 确保数据库使用 UTF-8 编码
2. 检查 Tomcat 配置
3. 验证 JSP 页面编码设置
4. 使用编码测试页面：`test-encoding.jsp`

### 页面显示异常
1. 检查浏览器控制台错误信息
2. 查看 Tomcat 日志文件
3. 验证 CSS/JS 文件路径
4. 使用系统测试页面：`test-user.jsp`

## 🚀 扩展功能建议

- **留言管理**：添加编辑、删除留言功能
- **分页显示**：当留言数量较多时分页显示
- **留言搜索**：按关键词搜索留言
- **文件上传**：支持图片等文件上传
- **邮件通知**：新留言邮件提醒
- **API 接口**：提供 REST API 接口

## 📄 许可证

本项目仅用于学习和演示目的。

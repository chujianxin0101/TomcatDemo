# TomcatDemo 项目结构说明

## 📁 新的目录结构

```
tomcatDemo/
├── src/main/
│   ├── java/com/tomcatdemo/           # Java 源代码
│   │   ├── config/                    # 配置类
│   │   │   └── DatabaseConfig.java    # 数据库配置
│   │   ├── servlet/                   # Servlet 控制器
│   │   │   ├── LoginServlet.java      # 登录处理 (原 Demo1Servlet)
│   │   │   ├── RegisterServlet.java   # 用户注册处理
│   │   │   └── MessageServlet.java    # 永久留言处理
│   │   ├── service/                   # 业务逻辑层
│   │   │   └── UserService.java       # 用户服务类
│   │   ├── filter/                    # 过滤器
│   │   │   └── CharacterEncodingFilter.java # 字符编码过滤器
│   │   ├── listener/                  # 监听器
│   │   │   └── AppInitListener.java   # 应用启动初始化监听器
│   │   └── util/                      # 工具类
│   │       └── DatabaseManager.java   # 数据库连接管理器
│   ├── resources/                     # 资源文件 (配置文件等)
│   └── webapp/                        # Web 资源
│       ├── css/                       # 样式文件
│       │   ├── style.css              # 首页样式
│       │   ├── login.css              # 登录和注册页样式
│       │   └── messageboard.css       # 留言板样式
│       ├── WEB-INF/
│       │   └── web.xml                # Web 应用配置
│       ├── index.jsp                  # 首页
│       ├── login.jsp                  # 登录页
│       ├── register.jsp               # 用户注册页
│       ├── messageboard.jsp           # 留言板主页
│       ├── db-status.jsp              # 数据库状态监控页
│       └── logout.jsp                 # 退出登录
├── database.sql                       # 数据库初始化脚本
├── README.md                          # 项目说明文档
├── PROJECT_STRUCTURE.md               # 项目结构说明 (本文件)
└── pom.xml                           # Maven 配置文件
```

## 🏗️ 架构分层说明

### 1. **配置层 (config)**
- **DatabaseConfig.java**: 数据库连接配置管理
- 职责：统一管理应用配置参数

### 2. **控制层 (servlet)**
- **LoginServlet.java**: 处理用户登录请求
- **RegisterServlet.java**: 处理用户注册请求  
- **MessageServlet.java**: 处理永久留言相关请求
- 职责：接收HTTP请求，调用业务逻辑，返回响应

### 3. **业务逻辑层 (service)**
- **UserService.java**: 用户相关业务逻辑
- 职责：实现核心业务功能，数据验证，业务规则处理

### 4. **过滤器层 (filter)**
- **CharacterEncodingFilter.java**: 字符编码统一处理
- 职责：请求预处理，响应后处理

### 5. **监听器层 (listener)**
- **AppInitListener.java**: 应用生命周期管理
- 职责：应用启动初始化，资源清理

### 6. **工具层 (util)**
- **DatabaseManager.java**: 数据库连接池管理
- 职责：提供通用工具方法，资源管理

## 🔄 重构改进点

### 1. **包命名规范化**
- 从 `main.com.demo` 改为 `com.tomcatdemo`
- 符合Java包命名约定

### 2. **功能模块化**
- 按功能职责分包组织代码
- 提高代码可维护性和可读性

### 3. **类名优化**
- `Demo1Servlet` → `LoginServlet` (更具语义化)
- 类名更清晰地表达功能

### 4. **依赖关系清晰化**
```
servlet → service → util/config
filter → (独立)
listener → config + util
```

## 📋 迁移对照表

| 原路径 | 新路径 | 说明 |
|--------|--------|------|
| `main.com.demo.Demo1Servlet` | `com.tomcatdemo.servlet.LoginServlet` | 登录处理，重命名 |
| `main.com.demo.RegisterServlet` | `com.tomcatdemo.servlet.RegisterServlet` | 注册处理 |
| `main.com.demo.MessageServlet` | `com.tomcatdemo.servlet.MessageServlet` | 留言处理 |
| `main.com.demo.UserService` | `com.tomcatdemo.service.UserService` | 用户服务 |
| `main.com.demo.DatabaseConfig` | `com.tomcatdemo.config.DatabaseConfig` | 数据库配置 |
| `main.com.demo.DatabaseManager` | `com.tomcatdemo.util.DatabaseManager` | 连接管理 |
| `main.com.demo.AppInitListener` | `com.tomcatdemo.listener.AppInitListener` | 启动监听 |
| `main.com.demo.CharacterEncodingFilter` | `com.tomcatdemo.filter.CharacterEncodingFilter` | 编码过滤 |

## 🚀 优势总结

### 1. **更好的可维护性**
- 代码按功能模块组织，便于定位和修改
- 清晰的分层架构，职责分离

### 2. **更强的可扩展性**
- 新功能可以按模块添加
- 便于团队协作开发

### 3. **更规范的命名**
- 符合Java企业级开发规范
- 提高代码专业性

### 4. **更清晰的依赖关系**
- 避免循环依赖
- 便于单元测试

## 🔧 注意事项

1. **IDE 项目刷新**: 重构后需要刷新IDE项目结构
2. **编译路径**: 确保IDE识别新的包结构
3. **部署验证**: 重新部署后验证所有功能正常
4. **文档更新**: 相关文档需要同步更新包名引用

## 📝 后续建议

1. **添加单元测试**: 为每个service类添加单元测试
2. **添加日志框架**: 使用Log4j或Logback替代System.out
3. **配置外部化**: 将数据库配置移到properties文件
4. **异常处理**: 添加统一的异常处理机制
5. **API文档**: 为servlet接口添加API文档

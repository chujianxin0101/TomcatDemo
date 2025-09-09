package com.tomcatdemo.listener;

import com.tomcatdemo.config.DatabaseConfig;
import com.tomcatdemo.util.DatabaseManager;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * 应用初始化监听器
 * 在应用启动时初始化数据库驱动和连接
 */
@WebListener
public class AppInitListener implements ServletContextListener {
    
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("=== TomcatDemo 应用启动初始化开始 ===");
        
        // 1. 初始化数据库驱动
        initDatabaseDriver();
        
        // 2. 测试数据库连接
        testDatabaseConnection();

        // 3. 初始化数据库连接管理器
        initDatabaseManager();

        // 4. 初始化应用配置
        initApplicationConfig(sce);
        
        System.out.println("=== TomcatDemo 应用启动初始化完成 ===");
    }
    
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("=== TomcatDemo 应用关闭清理开始 ===");

        // 1. 关闭数据库连接管理器
        shutdownDatabaseManager();

        // 2. 清理数据库驱动（可选）
        cleanupDatabaseDriver();

        System.out.println("=== TomcatDemo 应用关闭清理完成 ===");
    }
    
    /**
     * 初始化数据库驱动
     */
    private void initDatabaseDriver() {
        try {
            System.out.println("正在加载 MySQL 数据库驱动...");
            Class.forName(DatabaseConfig.getDbDriver());
            System.out.println("✅ MySQL 数据库驱动加载成功: " + DatabaseConfig.getDbDriver());
        } catch (ClassNotFoundException e) {
            System.err.println("❌ MySQL 数据库驱动加载失败: " + e.getMessage());
            System.err.println("请确保以下事项：");
            System.err.println("1. MySQL JDBC 驱动 JAR 文件已放置在 WEB-INF/lib/ 目录下");
            System.err.println("2. 驱动版本与 MySQL 服务器版本兼容");
            System.err.println("3. 驱动类名配置正确: " + DatabaseConfig.getDbDriver());
            
            // 记录到应用日志
            throw new RuntimeException("数据库驱动初始化失败", e);
        }
    }
    
    /**
     * 测试数据库连接
     */
    private void testDatabaseConnection() {
        System.out.println("正在测试数据库连接...");
        
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(
                DatabaseConfig.getDbUrl(), 
                DatabaseConfig.getDbUser(), 
                DatabaseConfig.getDbPassword()
            );
            
            if (conn != null && !conn.isClosed()) {
                System.out.println("✅ 数据库连接测试成功");
                System.out.println("   数据库URL: " + DatabaseConfig.getDbUrl());
                System.out.println("   数据库用户: " + DatabaseConfig.getDbUser());
                System.out.println("   连接状态: 正常");
                
                // 测试数据库版本
                String dbVersion = conn.getMetaData().getDatabaseProductVersion();
                System.out.println("   数据库版本: " + dbVersion);
                
            } else {
                System.err.println("❌ 数据库连接测试失败: 连接为空或已关闭");
            }
            
        } catch (SQLException e) {
            System.err.println("❌ 数据库连接测试失败: " + e.getMessage());
            System.err.println("请检查以下配置：");
            System.err.println("1. MySQL 服务是否正在运行");
            System.err.println("2. 数据库 URL 是否正确: " + DatabaseConfig.getDbUrl());
            System.err.println("3. 数据库用户名和密码是否正确");
            System.err.println("4. 数据库 'tomcat_demo' 是否已创建");
            System.err.println("5. 用户是否有访问该数据库的权限");
            
            // 不抛出异常，允许应用继续启动，但记录错误
            System.err.println("⚠️  应用将继续启动，但数据库功能可能不可用");
            
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("关闭测试连接时发生错误: " + e.getMessage());
                }
            }
        }
    }
    
    /**
     * 初始化数据库连接管理器
     */
    private void initDatabaseManager() {
        try {
            System.out.println("正在初始化数据库连接管理器...");
            DatabaseManager.initialize();

            // 显示连接统计信息
            DatabaseManager.ConnectionStats stats = DatabaseManager.getConnectionStats();
            System.out.println("✅ 数据库连接管理器初始化成功");
            System.out.println("   连接统计: " + stats.toString());

        } catch (Exception e) {
            System.err.println("❌ 数据库连接管理器初始化失败: " + e.getMessage());
            System.err.println("⚠️  应用将继续启动，但可能影响数据库操作性能");
        }
    }

    /**
     * 关闭数据库连接管理器
     */
    private void shutdownDatabaseManager() {
        try {
            DatabaseManager.shutdown();
        } catch (Exception e) {
            System.err.println("关闭数据库连接管理器时发生错误: " + e.getMessage());
        }
    }

    /**
     * 初始化应用配置
     */
    private void initApplicationConfig(ServletContextEvent sce) {
        System.out.println("正在初始化应用配置...");
        
        // 设置应用级别的配置参数
        sce.getServletContext().setAttribute("appName", "TomcatDemo留言板系统");
        sce.getServletContext().setAttribute("appVersion", "2.0.0");
        sce.getServletContext().setAttribute("startTime", new java.util.Date());
        
        // 初始化应用级别的留言列表（用于演示，实际项目中可能不需要）
        java.util.List<java.util.Map<String, Object>> globalMessages = 
            new java.util.ArrayList<java.util.Map<String, Object>>();
        sce.getServletContext().setAttribute("globalMessages", globalMessages);
        
        System.out.println("✅ 应用配置初始化完成");
        System.out.println("   应用名称: TomcatDemo留言板系统");
        System.out.println("   应用版本: 2.0.0");
        System.out.println("   启动时间: " + new java.util.Date());
    }
    
    /**
     * 清理数据库驱动
     */
    private void cleanupDatabaseDriver() {
        try {
            // 注销所有数据库驱动（可选，通常由容器自动处理）
            java.util.Enumeration<java.sql.Driver> drivers = DriverManager.getDrivers();
            while (drivers.hasMoreElements()) {
                java.sql.Driver driver = drivers.nextElement();
                if (driver.getClass().getClassLoader() == this.getClass().getClassLoader()) {
                    DriverManager.deregisterDriver(driver);
                    System.out.println("已注销数据库驱动: " + driver.getClass().getName());
                }
            }
        } catch (SQLException e) {
            System.err.println("清理数据库驱动时发生错误: " + e.getMessage());
        }
    }
}

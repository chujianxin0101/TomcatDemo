package com.tomcatdemo.config;

/**
 * 数据库配置类
 * 统一管理数据库连接参数
 */
public class DatabaseConfig {
    
    // 数据库连接配置
    public static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    public static final String DB_URL = "jdbc:mysql://localhost:3306/tomcat_demo?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai";
    public static final String DB_USER = "root";
    public static final String DB_PASSWORD = "root";
    
    // 连接池配置（如果使用连接池）
    public static final int MAX_CONNECTIONS = 10;
    public static final int MIN_CONNECTIONS = 2;
    public static final int CONNECTION_TIMEOUT = 30000; // 30秒
    
    // 数据库表名
    public static final String TABLE_MESSAGES = "messages";
    public static final String TABLE_USERS = "users";
    
    // 私有构造函数，防止实例化
    private DatabaseConfig() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
    
    /**
     * 获取数据库连接URL
     * @return 数据库连接URL
     */
    public static String getDbUrl() {
        return DB_URL;
    }
    
    /**
     * 获取数据库用户名
     * @return 数据库用户名
     */
    public static String getDbUser() {
        return DB_USER;
    }
    
    /**
     * 获取数据库密码
     * @return 数据库密码
     */
    public static String getDbPassword() {
        return DB_PASSWORD;
    }
    
    /**
     * 获取数据库驱动类名
     * @return 数据库驱动类名
     */
    public static String getDbDriver() {
        return DB_DRIVER;
    }
}

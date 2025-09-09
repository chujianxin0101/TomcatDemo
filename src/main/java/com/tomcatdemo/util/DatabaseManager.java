package com.tomcatdemo.util;

import com.tomcatdemo.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 数据库连接管理器
 * 提供数据库连接的获取、释放和监控功能
 */
public class DatabaseManager {
    
    // 连接统计
    private static final AtomicInteger totalConnections = new AtomicInteger(0);
    private static final AtomicInteger activeConnections = new AtomicInteger(0);
    
    // 连接池（简单实现，生产环境建议使用专业连接池如 HikariCP）
    private static final ConcurrentLinkedQueue<Connection> connectionPool = new ConcurrentLinkedQueue<>();
    private static final int MAX_POOL_SIZE = 10;
    private static final int MIN_POOL_SIZE = 2;
    
    // 初始化标志
    private static volatile boolean initialized = false;
    
    /**
     * 初始化数据库连接管理器
     */
    public static synchronized void initialize() {
        if (initialized) {
            return;
        }
        
        System.out.println("正在初始化数据库连接管理器...");
        
        try {
            // 预创建最小连接数
            for (int i = 0; i < MIN_POOL_SIZE; i++) {
                Connection conn = createNewConnection();
                if (conn != null) {
                    connectionPool.offer(conn);
                    totalConnections.incrementAndGet();
                }
            }
            
            initialized = true;
            System.out.println("✅ 数据库连接管理器初始化完成，预创建连接数: " + connectionPool.size());
            
        } catch (Exception e) {
            System.err.println("❌ 数据库连接管理器初始化失败: " + e.getMessage());
            throw new RuntimeException("数据库连接管理器初始化失败", e);
        }
    }
    
    /**
     * 获取数据库连接
     * @return 数据库连接
     * @throws SQLException 连接异常
     */
    public static Connection getConnection() throws SQLException {
        if (!initialized) {
            initialize();
        }
        
        Connection conn = null;
        
        // 尝试从连接池获取连接
        conn = connectionPool.poll();
        
        // 检查连接是否有效
        if (conn != null && (conn.isClosed() || !conn.isValid(3))) {
            try {
                conn.close();
            } catch (SQLException e) {
                // 忽略关闭异常
            }
            conn = null;
            totalConnections.decrementAndGet();
        }
        
        // 如果没有可用连接，创建新连接
        if (conn == null) {
            conn = createNewConnection();
            if (conn != null) {
                totalConnections.incrementAndGet();
            }
        }
        
        if (conn != null) {
            activeConnections.incrementAndGet();
        }
        
        return conn;
    }
    
    /**
     * 释放数据库连接
     * @param conn 要释放的连接
     */
    public static void releaseConnection(Connection conn) {
        if (conn == null) {
            return;
        }
        
        try {
            activeConnections.decrementAndGet();
            
            // 如果连接池未满且连接有效，放回连接池
            if (connectionPool.size() < MAX_POOL_SIZE && !conn.isClosed() && conn.isValid(3)) {
                connectionPool.offer(conn);
            } else {
                // 否则关闭连接
                conn.close();
                totalConnections.decrementAndGet();
            }
            
        } catch (SQLException e) {
            System.err.println("释放数据库连接时发生错误: " + e.getMessage());
            try {
                conn.close();
                totalConnections.decrementAndGet();
            } catch (SQLException closeException) {
                // 忽略关闭异常
            }
        }
    }
    
    /**
     * 创建新的数据库连接
     * @return 新的数据库连接
     * @throws SQLException 连接异常
     */
    private static Connection createNewConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(
                DatabaseConfig.getDbUrl(),
                DatabaseConfig.getDbUser(),
                DatabaseConfig.getDbPassword()
            );
            
            // 设置连接属性
            conn.setAutoCommit(true);
            
            return conn;
            
        } catch (SQLException e) {
            System.err.println("创建数据库连接失败: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * 获取连接统计信息
     * @return 连接统计信息
     */
    public static ConnectionStats getConnectionStats() {
        return new ConnectionStats(
            totalConnections.get(),
            activeConnections.get(),
            connectionPool.size(),
            MAX_POOL_SIZE,
            MIN_POOL_SIZE
        );
    }
    
    /**
     * 关闭所有连接池中的连接
     */
    public static synchronized void shutdown() {
        System.out.println("正在关闭数据库连接管理器...");
        
        Connection conn;
        int closedCount = 0;
        
        while ((conn = connectionPool.poll()) != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                    closedCount++;
                }
            } catch (SQLException e) {
                System.err.println("关闭连接时发生错误: " + e.getMessage());
            }
        }
        
        totalConnections.set(0);
        activeConnections.set(0);
        initialized = false;
        
        System.out.println("✅ 数据库连接管理器已关闭，关闭连接数: " + closedCount);
    }
    
    /**
     * 连接统计信息类
     */
    public static class ConnectionStats {
        private final int totalConnections;
        private final int activeConnections;
        private final int pooledConnections;
        private final int maxPoolSize;
        private final int minPoolSize;
        
        public ConnectionStats(int totalConnections, int activeConnections, 
                             int pooledConnections, int maxPoolSize, int minPoolSize) {
            this.totalConnections = totalConnections;
            this.activeConnections = activeConnections;
            this.pooledConnections = pooledConnections;
            this.maxPoolSize = maxPoolSize;
            this.minPoolSize = minPoolSize;
        }
        
        public int getTotalConnections() { return totalConnections; }
        public int getActiveConnections() { return activeConnections; }
        public int getPooledConnections() { return pooledConnections; }
        public int getMaxPoolSize() { return maxPoolSize; }
        public int getMinPoolSize() { return minPoolSize; }
        
        @Override
        public String toString() {
            return String.format(
                "ConnectionStats{total=%d, active=%d, pooled=%d, max=%d, min=%d}",
                totalConnections, activeConnections, pooledConnections, maxPoolSize, minPoolSize
            );
        }
    }
}

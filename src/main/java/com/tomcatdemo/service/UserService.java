package com.tomcatdemo.service;

import com.tomcatdemo.config.DatabaseConfig;
import com.tomcatdemo.util.DatabaseManager;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务类
 * 处理用户相关的数据库操作
 */
public class UserService {
    
    /**
     * 用户登录验证
     * @param username 用户名
     * @param password 密码（明文）
     * @return 用户信息Map，如果验证失败返回null
     */
    public static Map<String, Object> authenticateUser(String username, String password) {
        String sql = "SELECT id, username, password, nickname, email, create_time, last_login_time, status " +
                    "FROM users WHERE username = ? AND status = 1";
        
        Connection conn = null;
        try {
            conn = DatabaseManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String storedPassword = rs.getString("password");
                String hashedInputPassword = hashPassword(password);
                
                // 验证密码
                if (storedPassword.equals(hashedInputPassword)) {
                    // 密码正确，更新最后登录时间
                    updateLastLoginTime(rs.getInt("id"));
                    
                    // 返回用户信息
                    Map<String, Object> userInfo = new HashMap<String, Object>();
                    userInfo.put("id", rs.getInt("id"));
                    userInfo.put("username", rs.getString("username"));
                    userInfo.put("nickname", rs.getString("nickname"));
                    userInfo.put("email", rs.getString("email"));
                    userInfo.put("createTime", rs.getTimestamp("create_time"));
                    userInfo.put("lastLoginTime", rs.getTimestamp("last_login_time"));
                    
                    return userInfo;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("用户登录验证时发生错误: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseManager.releaseConnection(conn);
        }

        return null; // 验证失败
    }
    
    /**
     * 根据用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息Map，如果不存在返回null
     */
    public static Map<String, Object> getUserById(int userId) {
        String sql = "SELECT id, username, nickname, email, create_time, last_login_time, status " +
                    "FROM users WHERE id = ? AND status = 1";
        
        try (Connection conn = DriverManager.getConnection(
                DatabaseConfig.getDbUrl(), 
                DatabaseConfig.getDbUser(),
                DatabaseConfig.getDbPassword());
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Map<String, Object> userInfo = new HashMap<String, Object>();
                userInfo.put("id", rs.getInt("id"));
                userInfo.put("username", rs.getString("username"));
                userInfo.put("nickname", rs.getString("nickname"));
                userInfo.put("email", rs.getString("email"));
                userInfo.put("createTime", rs.getTimestamp("create_time"));
                userInfo.put("lastLoginTime", rs.getTimestamp("last_login_time"));
                
                return userInfo;
            }
            
        } catch (SQLException e) {
            System.err.println("根据ID获取用户信息时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * 根据用户名获取用户信息
     * @param username 用户名
     * @return 用户信息Map，如果不存在返回null
     */
    public static Map<String, Object> getUserByUsername(String username) {
        String sql = "SELECT id, username, nickname, email, create_time, last_login_time, status " +
                    "FROM users WHERE username = ? AND status = 1";
        
        try (Connection conn = DriverManager.getConnection(
                DatabaseConfig.getDbUrl(), 
                DatabaseConfig.getDbUser(), 
                DatabaseConfig.getDbPassword());
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Map<String, Object> userInfo = new HashMap<String, Object>();
                userInfo.put("id", rs.getInt("id"));
                userInfo.put("username", rs.getString("username"));
                userInfo.put("nickname", rs.getString("nickname"));
                userInfo.put("email", rs.getString("email"));
                userInfo.put("createTime", rs.getTimestamp("create_time"));
                userInfo.put("lastLoginTime", rs.getTimestamp("last_login_time"));
                
                return userInfo;
            }
            
        } catch (SQLException e) {
            System.err.println("根据用户名获取用户信息时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * 更新用户最后登录时间
     * @param userId 用户ID
     */
    private static void updateLastLoginTime(int userId) {
        String sql = "UPDATE users SET last_login_time = NOW() WHERE id = ?";
        
        try (Connection conn = DriverManager.getConnection(
                DatabaseConfig.getDbUrl(), 
                DatabaseConfig.getDbUser(), 
                DatabaseConfig.getDbPassword());
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("更新用户最后登录时间时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 获取用户总数
     * @return 用户总数
     */
    public static int getUserCount() {
        String sql = "SELECT COUNT(*) FROM users WHERE status = 1";
        
        try (Connection conn = DriverManager.getConnection(
                DatabaseConfig.getDbUrl(), 
                DatabaseConfig.getDbUser(), 
                DatabaseConfig.getDbPassword());
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("获取用户总数时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }
    
    /**
     * 密码加密（使用SHA-256）
     * @param password 明文密码
     * @return 加密后的密码
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes("UTF-8"));
            
            // 转换为十六进制字符串
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
            
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            System.err.println("密码加密失败: " + e.getMessage());
            // 如果加密失败，返回原密码（不推荐，仅用于演示）
            return password;
        }
    }
    
    /**
     * 验证密码强度
     * @param password 密码
     * @return 密码强度描述
     */
    public static String getPasswordStrength(String password) {
        if (password == null || password.length() < 6) {
            return "弱";
        }
        
        int score = 0;
        
        // 长度检查
        if (password.length() >= 8) score++;
        if (password.length() >= 12) score++;
        
        // 字符类型检查
        if (password.matches(".*[a-z].*")) score++; // 小写字母
        if (password.matches(".*[A-Z].*")) score++; // 大写字母
        if (password.matches(".*[0-9].*")) score++; // 数字
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) score++; // 特殊字符
        
        if (score <= 2) return "弱";
        if (score <= 4) return "中";
        return "强";
    }
}

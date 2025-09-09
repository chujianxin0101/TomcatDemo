package com.tomcatdemo.servlet;

import com.tomcatdemo.config.DatabaseConfig;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.regex.Pattern;

/**
 * 用户注册 Servlet
 * 处理用户注册请求，验证数据并保存到数据库
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    
    // 用户名验证正则表达式
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    // 邮箱验证正则表达式
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    
    // 数据库驱动已在 AppInitListener 中统一初始化，无需在此处重复初始化
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 设置编码
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");
        
        // 获取表单参数
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String nickname = req.getParameter("nickname");
        String email = req.getParameter("email");
        
        // 验证输入数据
        String validationError = validateInput(username, password, confirmPassword, nickname, email);
        if (validationError != null) {
            forwardWithError(req, resp, validationError);
            return;
        }
        
        // 检查用户名是否已存在
        if (isUsernameExists(username)) {
            forwardWithError(req, resp, "用户名已存在，请选择其他用户名！");
            return;
        }
        
        // 检查邮箱是否已存在（如果提供了邮箱）
        if (email != null && !email.trim().isEmpty() && isEmailExists(email)) {
            forwardWithError(req, resp, "邮箱已被注册，请使用其他邮箱！");
            return;
        }
        
        // 创建用户
        boolean success = createUser(username, password, nickname, email);
        
        if (success) {
            // 注册成功
            req.setAttribute("successMessage", "注册成功！即将跳转到登录页面...");
            RequestDispatcher dispatcher = req.getRequestDispatcher("/register.jsp");
            dispatcher.forward(req, resp);
        } else {
            forwardWithError(req, resp, "注册失败，请稍后重试！");
        }
    }
    
    /**
     * 验证输入数据
     */
    private String validateInput(String username, String password, String confirmPassword, 
                                String nickname, String email) {
        // 验证用户名
        if (username == null || username.trim().isEmpty()) {
            return "用户名不能为空！";
        }
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            return "用户名只能包含字母、数字和下划线，长度3-20位！";
        }
        
        // 验证密码
        if (password == null || password.length() < 6 || password.length() > 50) {
            return "密码长度必须在6-50位之间！";
        }
        
        // 验证确认密码
        if (!password.equals(confirmPassword)) {
            return "两次输入的密码不一致！";
        }
        
        // 验证昵称
        if (nickname != null && nickname.length() > 50) {
            return "昵称长度不能超过50个字符！";
        }
        
        // 验证邮箱
        if (email != null && !email.trim().isEmpty()) {
            if (email.length() > 100) {
                return "邮箱长度不能超过100个字符！";
            }
            if (!EMAIL_PATTERN.matcher(email).matches()) {
                return "请输入有效的邮箱地址！";
            }
        }
        
        return null; // 验证通过
    }
    
    /**
     * 检查用户名是否已存在
     */
    private boolean isUsernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        
        try (Connection conn = DriverManager.getConnection(
                DatabaseConfig.getDbUrl(), 
                DatabaseConfig.getDbUser(), 
                DatabaseConfig.getDbPassword());
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("检查用户名是否存在时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * 检查邮箱是否已存在
     */
    private boolean isEmailExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        
        try (Connection conn = DriverManager.getConnection(
                DatabaseConfig.getDbUrl(), 
                DatabaseConfig.getDbUser(), 
                DatabaseConfig.getDbPassword());
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("检查邮箱是否存在时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * 创建新用户
     */
    private boolean createUser(String username, String password, String nickname, String email) {
        String sql = "INSERT INTO users (username, password, nickname, email, create_time) VALUES (?, ?, ?, ?, NOW())";
        
        try (Connection conn = DriverManager.getConnection(
                DatabaseConfig.getDbUrl(), 
                DatabaseConfig.getDbUser(), 
                DatabaseConfig.getDbPassword());
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            // 密码加密
            String hashedPassword = hashPassword(password);
            
            pstmt.setString(1, username);
            pstmt.setString(2, hashedPassword);
            pstmt.setString(3, nickname != null && !nickname.trim().isEmpty() ? nickname : username);
            pstmt.setString(4, email != null && !email.trim().isEmpty() ? email : null);
            
            int rowsAffected = pstmt.executeUpdate();
            System.out.println("用户注册成功，影响行数: " + rowsAffected);
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("创建用户时发生错误: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 密码加密（使用SHA-256）
     */
    private String hashPassword(String password) {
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
     * 转发到注册页面并显示错误信息
     */
    private void forwardWithError(HttpServletRequest req, HttpServletResponse resp, String errorMessage) 
            throws ServletException, IOException {
        req.setAttribute("errorMessage", errorMessage);
        // 保留用户输入的数据（除了密码）
        req.setAttribute("username", req.getParameter("username"));
        req.setAttribute("nickname", req.getParameter("nickname"));
        req.setAttribute("email", req.getParameter("email"));
        
        RequestDispatcher dispatcher = req.getRequestDispatcher("/register.jsp");
        dispatcher.forward(req, resp);
    }
}

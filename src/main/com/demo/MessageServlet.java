package main.com.demo;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.*;
import java.util.Date;

/**
 * 处理永久留言的 Servlet
 * 负责将留言数据持久化到数据库
 */
@WebServlet("/message")
public class MessageServlet extends HttpServlet {
    
    // 使用数据库配置类
    
    @Override
    public void init() throws ServletException {
        super.init();
        // 加载 MySQL 驱动
        try {
            Class.forName(DatabaseConfig.getDbDriver());
            System.out.println("MySQL 驱动加载成功");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL 驱动加载失败: " + e.getMessage());
            throw new ServletException("数据库驱动加载失败", e);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 设置编码
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");
        
        // 检查用户是否登录
        String username = (String) req.getSession().getAttribute("username");
        if (username == null) {
            resp.sendRedirect("login.jsp");
            return;
        }
        
        // 获取留言内容
        String content = (String) req.getAttribute("content");
        String author = username;
        
        if (content == null) {
            content = req.getParameter("content");
        }
        
        if (content == null || content.trim().isEmpty()) {
            resp.sendRedirect("messageboard.jsp?error=empty_content");
            return;
        }
        
        // 保存到数据库
        boolean success = saveMessageToDatabase(author, content.trim());
        
        if (success) {
            // 成功后重定向到留言板
            resp.sendRedirect("messageboard.jsp?success=1");
        } else {
            // 失败后重定向并显示错误
            resp.sendRedirect("messageboard.jsp?error=db_error");
        }
    }
    
    /**
     * 将留言保存到数据库
     */
    private boolean saveMessageToDatabase(String author, String content) {
        String sql = "INSERT INTO messages (author, content, create_time, message_type) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(
                DatabaseConfig.getDbUrl(),
                DatabaseConfig.getDbUser(),
                DatabaseConfig.getDbPassword());
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, author);
            pstmt.setString(2, content);
            pstmt.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
            pstmt.setString(4, "permanent");
            
            int rowsAffected = pstmt.executeUpdate();
            System.out.println("留言保存成功，影响行数: " + rowsAffected);
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("保存留言到数据库失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 从数据库获取所有永久留言
     */
    public static java.util.List<java.util.Map<String, Object>> getPermanentMessages() {
        java.util.List<java.util.Map<String, Object>> messages = new java.util.ArrayList<java.util.Map<String, Object>>();
        String sql = "SELECT id, author, content, create_time FROM messages WHERE message_type = 'permanent' ORDER BY create_time DESC";
        
        try (Connection conn = DriverManager.getConnection(
                DatabaseConfig.getDbUrl(),
                DatabaseConfig.getDbUser(),
                DatabaseConfig.getDbPassword());
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                java.util.Map<String, Object> message = new java.util.HashMap<String, Object>();
                message.put("id", rs.getLong("id"));
                message.put("author", rs.getString("author"));
                message.put("content", rs.getString("content"));
                message.put("time", rs.getTimestamp("create_time"));
                message.put("type", "permanent");
                messages.add(message);
            }
            
        } catch (SQLException e) {
            System.err.println("从数据库获取留言失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        return messages;
    }
}

<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%
    request.setCharacterEncoding("UTF-8");
    response.setCharacterEncoding("UTF-8");
    response.setContentType("text/html;charset=UTF-8");
    
    // 检查用户是否已登录
    String username = (String) session.getAttribute("username");
    if (username == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    
    // 获取会话信息
    String sessionId = session.getId();
    long creationTime = session.getCreationTime();
    long lastAccessedTime = session.getLastAccessedTime();
    int maxInactiveInterval = session.getMaxInactiveInterval();
    
    // 获取会话留言数量
    java.util.List<java.util.Map<String, Object>> sessionMessages = 
        (java.util.List<java.util.Map<String, Object>>) session.getAttribute("sessionMessages");
    int messageCount = sessionMessages != null ? sessionMessages.size() : 0;
%>
<!DOCTYPE html>
<html>
<head>
    <title>会话信息演示 - TomcatDemo</title>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" type="text/css" href="css/messageboard.css">
    <style>
        .session-info {
            background: white;
            border-radius: 12px;
            padding: 25px;
            margin: 20px auto;
            max-width: 600px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
        }
        .info-row {
            display: flex;
            justify-content: space-between;
            padding: 10px 0;
            border-bottom: 1px solid #e5e7eb;
        }
        .info-row:last-child {
            border-bottom: none;
        }
        .info-label {
            font-weight: 600;
            color: #374151;
        }
        .info-value {
            color: #6b7280;
            font-family: monospace;
        }
        .demo-actions {
            text-align: center;
            margin: 20px 0;
        }
        .demo-btn {
            display: inline-block;
            padding: 10px 20px;
            margin: 5px;
            background: #4facfe;
            color: white;
            text-decoration: none;
            border-radius: 6px;
            transition: background 0.3s ease;
        }
        .demo-btn:hover {
            background: #3b9ae1;
        }
        .demo-btn.danger {
            background: #ef4444;
        }
        .demo-btn.danger:hover {
            background: #dc2626;
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>🔍 会话信息演示</h1>
            <div class="user-info">
                <span class="welcome-text">当前用户：<strong><%= username %></strong></span>
                <a href="messageboard.jsp" class="logout-btn">返回留言板</a>
            </div>
        </div>
        
        <div class="session-info">
            <h2 style="margin-bottom: 20px; color: #4facfe;">📊 当前会话信息</h2>
            
            <div class="info-row">
                <span class="info-label">会话ID：</span>
                <span class="info-value"><%= sessionId %></span>
            </div>
            
            <div class="info-row">
                <span class="info-label">创建时间：</span>
                <span class="info-value"><%= new java.util.Date(creationTime) %></span>
            </div>
            
            <div class="info-row">
                <span class="info-label">最后访问：</span>
                <span class="info-value"><%= new java.util.Date(lastAccessedTime) %></span>
            </div>
            
            <div class="info-row">
                <span class="info-label">超时时间：</span>
                <span class="info-value"><%= maxInactiveInterval %> 秒 (<%= maxInactiveInterval/60 %> 分钟)</span>
            </div>
            
            <div class="info-row">
                <span class="info-label">会话留言数：</span>
                <span class="info-value"><%= messageCount %> 条</span>
            </div>
        </div>
        
        <div class="session-info">
            <h2 style="margin-bottom: 20px; color: #4facfe;">💡 会话留言特性说明</h2>
            
            <div style="line-height: 1.8; color: #374151;">
                <p><strong>🔒 隔离性：</strong>每个用户的会话留言完全独立，互不影响</p>
                <p><strong>⏱️ 临时性：</strong>会话留言存储在服务器内存中，会话结束后自动清除</p>
                <p><strong>🚪 生命周期：</strong>会话留言在以下情况会消失：</p>
                <ul style="margin-left: 20px;">
                    <li>用户主动退出登录</li>
                    <li>会话超时（<%= maxInactiveInterval/60 %> 分钟无操作）</li>
                    <li>服务器重启</li>
                    <li>浏览器关闭（取决于会话配置）</li>
                </ul>
                <p><strong>💾 对比永久留言：</strong>永久留言存储在数据库中，所有用户可见且永久保存</p>
            </div>
        </div>
        
        <div class="demo-actions">
            <a href="messageboard.jsp" class="demo-btn">📝 发布留言</a>
            <a href="javascript:location.reload()" class="demo-btn">🔄 刷新页面</a>
            <a href="logout.jsp" class="demo-btn danger">🚪 退出登录（清除会话）</a>
        </div>
        
        <div class="session-info">
            <h2 style="margin-bottom: 20px; color: #4facfe;">🧪 测试建议</h2>
            
            <div style="line-height: 1.8; color: #374151;">
                <p><strong>测试步骤：</strong></p>
                <ol style="margin-left: 20px;">
                    <li>在留言板中发布几条"会话留言"</li>
                    <li>打开新的浏览器窗口，用相同账号登录</li>
                    <li>观察两个窗口中的会话留言是否不同</li>
                    <li>在一个窗口中退出登录，再重新登录</li>
                    <li>观察之前的会话留言是否已消失</li>
                </ol>
                
                <p style="margin-top: 15px;"><strong>💡 提示：</strong>每次登录都会创建新的会话，会话留言也会重新开始。</p>
            </div>
        </div>
    </div>
</body>
</html>

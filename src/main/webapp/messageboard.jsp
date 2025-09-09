<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="javax.servlet.RequestDispatcher" %>
<%
    // 设置请求和响应编码
    request.setCharacterEncoding("UTF-8");
    response.setCharacterEncoding("UTF-8");
    response.setContentType("text/html;charset=UTF-8");
%>
<%
    // 检查用户是否已登录
    String username = (String) session.getAttribute("username");
    String nickname = (String) session.getAttribute("nickname");
    if (username == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    // 如果没有昵称，使用用户名
    String displayName = (nickname != null && !nickname.trim().isEmpty()) ? nickname : username;
    
    // 获取会话留言列表（从session scope中获取，每个用户独立）
    List<Map<String, Object>> sessionMessages = (List<Map<String, Object>>) session.getAttribute("sessionMessages");
    if (sessionMessages == null) {
        sessionMessages = new ArrayList<Map<String, Object>>();
        session.setAttribute("sessionMessages", sessionMessages);
    }

    // 获取永久留言列表（从数据库中获取）
    List<Map<String, Object>> permanentMessages = new ArrayList<Map<String, Object>>();
    try {
        permanentMessages = com.tomcatdemo.servlet.MessageServlet.getPermanentMessages();
    } catch (Exception e) {
        System.err.println("获取永久留言失败: " + e.getMessage());
    }

    // 合并所有留言并按时间排序
    List<Map<String, Object>> allMessages = new ArrayList<Map<String, Object>>();
    allMessages.addAll(sessionMessages);
    allMessages.addAll(permanentMessages);

    // 按时间倒序排序
    Collections.sort(allMessages, new Comparator<Map<String, Object>>() {
        public int compare(Map<String, Object> m1, Map<String, Object> m2) {
            Date time1 = (Date) m1.get("time");
            Date time2 = (Date) m2.get("time");
            return time2.compareTo(time1); // 倒序
        }
    });
    // 处理新留言提交
    if ("POST".equals(request.getMethod()) && request.getParameter("content") != null) {
        String content = request.getParameter("content");
        String messageType = request.getParameter("messageType");

        if (content != null && !content.trim().isEmpty()) {
            if ("permanent".equals(messageType)) {
                // 永久留言：转发到 Servlet 处理
                request.setAttribute("content", content.trim());
                request.setAttribute("author", username);
                RequestDispatcher dispatcher = request.getRequestDispatcher("/message");
                dispatcher.forward(request, response);
                return;
            } else {
                // 会话留言：保存到 application scope
                Map<String, Object> message = new HashMap<String, Object>();
                message.put("author", displayName);
                message.put("content", content.trim());
                message.put("time", new Date());
                message.put("type", "session");
                message.put("id", System.currentTimeMillis());

                // 将新留言添加到会话留言列表开头
                sessionMessages.add(0, message);

                // 重定向避免重复提交
                response.sendRedirect("messageboard.jsp");
                return;
            }
        }
    }
    
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
%>
<!DOCTYPE html>
<html>
<head>
    <title>留言板 - TomcatDemo</title>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" type="text/css" href="css/messageboard.css">
</head>
<body>
    <div class="container">
        <!-- 头部区域 -->
        <div class="header">
            <h1>💬 留言板</h1>
            <div class="user-info">
                <span class="welcome-text">欢迎您，<strong><%= displayName %></strong>！</span>
                <a href="logout.jsp" class="logout-btn">退出登录</a>
            </div>
        </div>
        
        <!-- 留言发布区域 -->
        <div class="message-form">
            <form method="post" id="messageForm">
                <div class="form-group">
                    <label>留言类型：</label>
                    <div class="message-type-selector">
                        <label class="radio-option">
                            <input type="radio" name="messageType" value="session" checked>
                            <span class="radio-custom"></span>
                            <span class="radio-label">会话留言</span>
                            <small class="radio-desc">仅在您的当前会话中保存，退出登录或会话过期后消失</small>
                        </label>
                        <label class="radio-option">
                            <input type="radio" name="messageType" value="permanent">
                            <span class="radio-custom"></span>
                            <span class="radio-label">永久留言</span>
                            <small class="radio-desc">保存到数据库，永久保存</small>
                        </label>
                    </div>
                </div>
                <div class="form-group">
                    <label for="content">发表留言：</label>
                    <textarea
                        id="content"
                        name="content"
                        class="form-control"
                        placeholder="请输入您的留言内容..."
                        required
                        maxlength="500"></textarea>
                </div>
                <button type="submit" class="submit-btn">发布留言</button>
            </form>
        </div>
        
        <!-- 留言列表区域 -->
        <div class="messages-section">
            <h2 class="section-title">
                所有留言
                <span class="message-count"><%= allMessages.size() %></span>
                <small style="margin-left: 10px; font-size: 14px; color: #6b7280;">
                    (我的会话: <%= sessionMessages.size() %> | 全部永久: <%= permanentMessages.size() %>)
                </small>
            </h2>

            <!-- 留言说明 -->
            <% if (!sessionMessages.isEmpty() || !permanentMessages.isEmpty()) { %>
                <div class="message-info">
                    <div class="info-item">
                        <span class="info-icon">⏱️</span>
                        <span class="info-text">会话留言仅您可见，退出登录后消失</span>
                    </div>
                    <div class="info-item">
                        <span class="info-icon">💾</span>
                        <span class="info-text">永久留言所有用户可见，永久保存</span>
                    </div>
                </div>
            <% } %>

            <div class="messages-list">
                <% if (allMessages.isEmpty()) { %>
                    <div class="no-messages">
                        <p>还没有留言，快来发表第一条留言吧！</p>
                        <div class="message-tips">
                            <p><strong>💡 提示：</strong></p>
                            <p>• <strong>会话留言</strong>：只有您能看到，适合记录个人笔记</p>
                            <p>• <strong>永久留言</strong>：所有用户都能看到，适合公共交流</p>
                        </div>
                    </div>
                <% } else { %>
                    <% for (Map<String, Object> message : allMessages) { %>
                        <div class="message-item">
                            <div class="message-header">
                                <div class="message-author-info">
                                    <span class="message-author">
                                        👤 <%= message.get("author") %>
                                    </span>
                                    <span class="message-type-badge <%= "permanent".equals(message.get("type")) ? "permanent" : "session" %>">
                                        <%= "permanent".equals(message.get("type")) ? "💾 永久" : "⏱️ 会话" %>
                                    </span>
                                </div>
                                <span class="message-time">
                                    🕒 <%= sdf.format((Date) message.get("time")) %>
                                </span>
                            </div>
                            <div class="message-content">
                                <%
                                    String content = (String) message.get("content");
                                    // HTML转义防止XSS攻击
//                                    content = content.replace("&", "&amp;")
//                                                   .replace("<", "&lt;")
//                                                   .replace(">", "&gt;")
//                                                   .replace("\"", "&quot;")
//                                                   .replace("'", "&#x27;")
//                                                   .replace("\n", "<br>");
                                %>
                                <%= content %>
                            </div>
                        </div>
                    <% } %>
                <% } %>
            </div>
        </div>
    </div>
    
    <script>
        // 自动调整文本域高度
        const textarea = document.getElementById('content');
        textarea.addEventListener('input', function() {
            this.style.height = 'auto';
            this.style.height = Math.min(this.scrollHeight, 200) + 'px';
        });
        
        // 字符计数
        textarea.addEventListener('input', function() {
            const maxLength = 500;
            const currentLength = this.value.length;
            
            // 如果还没有计数器，创建一个
            let counter = document.getElementById('char-counter');
            if (!counter) {
                counter = document.createElement('div');
                counter.id = 'char-counter';
                counter.style.cssText = 'text-align: right; font-size: 12px; color: #6b7280; margin-top: 5px;';
                this.parentNode.appendChild(counter);
            }
            
            counter.textContent = currentLength + '/' + maxLength;
            
            // 接近限制时改变颜色
            if (currentLength > maxLength * 0.9) {
                counter.style.color = '#dc2626';
            } else {
                counter.style.color = '#6b7280';
            }
        });
        
        // 处理表单提交
        document.getElementById('messageForm').addEventListener('submit', function(e) {
            const messageType = document.querySelector('input[name="messageType"]:checked').value;

            if (messageType === 'session') {
                // 会话留言：提交到当前页面
                this.action = 'messageboard.jsp';
            } else {
                // 永久留言：提交到 MessageServlet
                this.action = 'message';
            }
        });

        // 页面加载完成后的动画效果
        document.addEventListener('DOMContentLoaded', function() {
            const messageItems = document.querySelectorAll('.message-item');
            messageItems.forEach((item, index) => {
                item.style.animationDelay = (index * 0.1) + 's';
            });
        });
    </script>
</body>
</html>

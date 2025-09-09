<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Welcome</title>
    <meta charset="UTF-8">
    <link rel="stylesheet" type="text/css" href="css/style.css">
</head>
<body>
    <div class="container">
        <h2>Welcome to TomcatDemo!</h2>
        <p>一个功能完整的留言板系统</p>
        <div style="display: flex; gap: 15px; justify-content: center; margin-top: 20px; flex-wrap: wrap;">
            <a href="login.jsp" class="btn">立即登录</a>
            <a href="register.jsp" class="btn" style="background-color: #10b981;">注册账号</a>
        </div>
        <div style="margin-top: 30px; padding: 20px; background: rgba(255,255,255,0.1); border-radius: 10px;">
            <h3 style="color: #333; margin-bottom: 15px;">✨ 系统特色</h3>
            <ul style="text-align: left; color: #666; line-height: 1.8;">
                <li>🔐 <strong>用户注册登录</strong>：安全的用户认证系统</li>
                <li>💬 <strong>会话留言</strong>：个人私有留言，会话结束后自动清除</li>
                <li>💾 <strong>永久留言</strong>：公共留言板，所有用户可见</li>
                <li>📱 <strong>响应式设计</strong>：完美适配桌面和移动设备</li>
                <li>🎨 <strong>现代化界面</strong>：美观的用户界面和流畅的交互体验</li>
            </ul>
        </div>
    </div>

    <!-- 或者使用自动跳转 (3秒后自动跳转) -->
    <!--
    <script>
        setTimeout(function() {
            window.location.href = 'login.jsp';
        }, 3000);
    </script>
    <p>You will be redirected to login page in 3 seconds...</p>
    -->
</body>
</html>

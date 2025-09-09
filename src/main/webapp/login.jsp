<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Login Page</title>
    <meta charset="UTF-8">
    <link rel="stylesheet" type="text/css" href="css/login.css">
</head>
<body>
    <div class="login-container">
        <h2>User Login</h2>

        <!-- 错误信息通知条 -->
        <% String errorMessage = (String) request.getAttribute("errorMessage"); %>
        <% if (errorMessage != null) { %>
            <div id="errorNotification" class="error-notification">
                <div class="notification-content">
                    <div class="error-icon">⚠️</div>
                    <span class="error-message"><%= errorMessage %></span>
                    <div class="notification-actions">
                        <div class="progress-bar">
                            <div class="progress-fill" id="progressFill"></div>
                        </div>
                        <span class="countdown-text"><span id="countdown">3</span>s</span>
                        <button class="close-btn" id="closeNotification">&times;</button>
                    </div>
                </div>
            </div>
        <% } %>

        <form action="login" method="post">
            <div class="form-group">
                <label for="username">Username:</label>
                <input type="text" id="username" name="username"
                       value="<%= request.getAttribute("username") != null ? request.getAttribute("username") : "" %>"
                       required>
            </div>
            
            <div class="form-group">
                <label for="password">Password:</label>
                <input type="password" id="password" name="password" required>
            </div>
            
            <button type="submit" class="login-btn">Login</button>
        </form>
        
        <div class="register-links">
            <a href="register.jsp" class="back-link">还没有账号？立即注册</a>
            <a href="index.jsp" class="back-link">← 返回首页</a>
        </div>
    </div>

    <!-- JavaScript for notification -->
    <% if (errorMessage != null) { %>
    <script>
        let countdownTimer;
        let progressTimer;

        // 关闭通知条函数
        function closeNotification() {
            const notification = document.getElementById('errorNotification');
            notification.classList.add('hide');
            document.body.classList.remove('notification-active');

            // 清除定时器
            if (countdownTimer) clearInterval(countdownTimer);
            if (progressTimer) clearInterval(progressTimer);

            setTimeout(() => {
                notification.style.display = 'none';
            }, 300);
        }

        // 启动倒计时和进度条
        function startCountdown() {
            let timeLeft = 3;
            const countdownElement = document.getElementById('countdown');
            const progressFill = document.getElementById('progressFill');

            // 倒计时
            countdownTimer = setInterval(() => {
                timeLeft--;
                countdownElement.textContent = timeLeft;

                if (timeLeft <= 0) {
                    clearInterval(countdownTimer);
                    closeNotification();
                }
            }, 1000);

            // 进度条动画
            let progress = 0;
            progressTimer = setInterval(() => {
                progress += 100 / 30; // 3秒 = 30个100ms间隔
                progressFill.style.width = progress + '%';

                if (progress >= 100) {
                    clearInterval(progressTimer);
                }
            }, 100);
        }

        // 页面加载完成后显示通知条
        document.addEventListener('DOMContentLoaded', function() {
            const notification = document.getElementById('errorNotification');
            const closeBtn = document.getElementById('closeNotification');

            // 显示通知条
            document.body.classList.add('notification-active');
            setTimeout(() => {
                notification.classList.add('show');
            }, 100);

            // 启动倒计时
            startCountdown();

            // 绑定关闭事件
            closeBtn.addEventListener('click', closeNotification);

            // 自动聚焦到用户名输入框，方便用户继续输入
            setTimeout(() => {
                const usernameInput = document.getElementById('username');
                if (usernameInput) {
                    usernameInput.focus();
                    // 将光标移到输入框末尾
                    usernameInput.setSelectionRange(usernameInput.value.length, usernameInput.value.length);
                }
            }, 500);
        });
    </script>
    <% } %>
</body>
</html>

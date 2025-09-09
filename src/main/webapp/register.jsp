<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%
    request.setCharacterEncoding("UTF-8");
    response.setCharacterEncoding("UTF-8");
    response.setContentType("text/html;charset=UTF-8");
%>
<!DOCTYPE html>
<html>
<head>
    <title>用户注册 - TomcatDemo</title>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" type="text/css" href="css/login.css">
</head>
<body>
    <div class="login-container">
        <h2>用户注册</h2>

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

        <!-- 成功信息通知条 -->
        <% String successMessage = (String) request.getAttribute("successMessage"); %>
        <% if (successMessage != null) { %>
            <div id="successNotification" class="success-notification">
                <div class="notification-content">
                    <div class="success-icon">✅</div>
                    <span class="success-message"><%= successMessage %></span>
                    <div class="notification-actions">
                        <div class="progress-bar">
                            <div class="progress-fill" id="successProgressFill"></div>
                        </div>
                        <span class="countdown-text"><span id="successCountdown">3</span>s</span>
                        <button class="close-btn" id="closeSuccessNotification">&times;</button>
                    </div>
                </div>
            </div>
        <% } %>

        <form action="register" method="post" id="registerForm">
            <div class="form-group">
                <label for="username">用户名：</label>
                <input type="text" id="username" name="username" 
                       value="<%= request.getAttribute("username") != null ? request.getAttribute("username") : "" %>" 
                       required minlength="3" maxlength="20"
                       pattern="[a-zA-Z0-9_]+"
                       title="用户名只能包含字母、数字和下划线，长度3-20位">
                <small class="field-hint">用户名只能包含字母、数字和下划线，长度3-20位</small>
            </div>
            
            <div class="form-group">
                <label for="password">密码：</label>
                <input type="password" id="password" name="password" 
                       required minlength="6" maxlength="50"
                       title="密码长度6-50位">
                <small class="field-hint">密码长度6-50位</small>
            </div>
            
            <div class="form-group">
                <label for="confirmPassword">确认密码：</label>
                <input type="password" id="confirmPassword" name="confirmPassword" 
                       required minlength="6" maxlength="50"
                       title="请再次输入密码">
                <small class="field-hint">请再次输入相同的密码</small>
            </div>
            
            <div class="form-group">
                <label for="nickname">昵称：</label>
                <input type="text" id="nickname" name="nickname" 
                       value="<%= request.getAttribute("nickname") != null ? request.getAttribute("nickname") : "" %>" 
                       maxlength="50"
                       title="昵称最多50个字符">
                <small class="field-hint">昵称最多50个字符（可选）</small>
            </div>
            
            <div class="form-group">
                <label for="email">邮箱：</label>
                <input type="email" id="email" name="email" 
                       value="<%= request.getAttribute("email") != null ? request.getAttribute("email") : "" %>" 
                       maxlength="100"
                       title="请输入有效的邮箱地址">
                <small class="field-hint">请输入有效的邮箱地址（可选）</small>
            </div>
            
            <button type="submit" class="login-btn">注册账号</button>
        </form>
        
        <div class="register-links">
            <a href="login.jsp" class="back-link">← 已有账号？立即登录</a>
            <a href="index.jsp" class="back-link">返回首页</a>
        </div>
    </div>

    <!-- JavaScript for notifications and form validation -->
    <script>
        // 密码确认验证
        document.getElementById('confirmPassword').addEventListener('input', function() {
            const password = document.getElementById('password').value;
            const confirmPassword = this.value;
            
            if (confirmPassword && password !== confirmPassword) {
                this.setCustomValidity('两次输入的密码不一致');
            } else {
                this.setCustomValidity('');
            }
        });
        
        // 用户名实时验证
        document.getElementById('username').addEventListener('input', function() {
            const username = this.value;
            const pattern = /^[a-zA-Z0-9_]+$/;
            
            if (username && !pattern.test(username)) {
                this.setCustomValidity('用户名只能包含字母、数字和下划线');
            } else {
                this.setCustomValidity('');
            }
        });
        
        // 表单提交验证
        document.getElementById('registerForm').addEventListener('submit', function(e) {
            const password = document.getElementById('password').value;
            const confirmPassword = document.getElementById('confirmPassword').value;
            
            if (password !== confirmPassword) {
                e.preventDefault();
                alert('两次输入的密码不一致，请重新输入！');
                return false;
            }
        });
    </script>

    <!-- 通知条JavaScript -->
    <% if (errorMessage != null) { %>
    <script>
        // 错误通知条逻辑（复用login.jsp的代码）
        let countdownTimer;
        let progressTimer;
        
        function closeNotification() {
            const notification = document.getElementById('errorNotification');
            notification.classList.add('hide');
            document.body.classList.remove('notification-active');
            
            if (countdownTimer) clearInterval(countdownTimer);
            if (progressTimer) clearInterval(progressTimer);
            
            setTimeout(() => {
                notification.style.display = 'none';
            }, 300);
        }
        
        function startCountdown() {
            let timeLeft = 3;
            const countdownElement = document.getElementById('countdown');
            const progressFill = document.getElementById('progressFill');
            
            countdownTimer = setInterval(() => {
                timeLeft--;
                countdownElement.textContent = timeLeft;
                
                if (timeLeft <= 0) {
                    clearInterval(countdownTimer);
                    closeNotification();
                }
            }, 1000);
            
            let progress = 0;
            progressTimer = setInterval(() => {
                progress += 100 / 30;
                progressFill.style.width = progress + '%';
                
                if (progress >= 100) {
                    clearInterval(progressTimer);
                }
            }, 100);
        }
        
        document.addEventListener('DOMContentLoaded', function() {
            const notification = document.getElementById('errorNotification');
            const closeBtn = document.getElementById('closeNotification');
            
            document.body.classList.add('notification-active');
            setTimeout(() => {
                notification.classList.add('show');
            }, 100);
            
            startCountdown();
            closeBtn.addEventListener('click', closeNotification);
        });
    </script>
    <% } %>

    <% if (successMessage != null) { %>
    <script>
        // 成功通知条逻辑
        let successCountdownTimer;
        let successProgressTimer;
        
        function closeSuccessNotification() {
            const notification = document.getElementById('successNotification');
            notification.classList.add('hide');
            document.body.classList.remove('notification-active');
            
            if (successCountdownTimer) clearInterval(successCountdownTimer);
            if (successProgressTimer) clearInterval(successProgressTimer);
            
            setTimeout(() => {
                notification.style.display = 'none';
            }, 300);
        }
        
        function startSuccessCountdown() {
            let timeLeft = 3;
            const countdownElement = document.getElementById('successCountdown');
            const progressFill = document.getElementById('successProgressFill');
            
            successCountdownTimer = setInterval(() => {
                timeLeft--;
                countdownElement.textContent = timeLeft;
                
                if (timeLeft <= 0) {
                    clearInterval(successCountdownTimer);
                    closeSuccessNotification();
                    // 注册成功后自动跳转到登录页面
                    window.location.href = 'login.jsp';
                }
            }, 1000);
            
            let progress = 0;
            successProgressTimer = setInterval(() => {
                progress += 100 / 30;
                progressFill.style.width = progress + '%';
                
                if (progress >= 100) {
                    clearInterval(successProgressTimer);
                }
            }, 100);
        }
        
        document.addEventListener('DOMContentLoaded', function() {
            const notification = document.getElementById('successNotification');
            const closeBtn = document.getElementById('closeSuccessNotification');
            
            document.body.classList.add('notification-active');
            setTimeout(() => {
                notification.classList.add('show');
            }, 100);
            
            startSuccessCountdown();
            closeBtn.addEventListener('click', function() {
                closeSuccessNotification();
                window.location.href = 'login.jsp';
            });
        });
    </script>
    <% } %>
</body>
</html>

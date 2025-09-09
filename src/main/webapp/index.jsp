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
        <p>Please login to continue:</p>
        <a href="login.jsp" class="btn">Go to Login</a>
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

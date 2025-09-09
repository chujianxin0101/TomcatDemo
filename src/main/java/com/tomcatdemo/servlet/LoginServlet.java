package com.tomcatdemo.servlet;

import com.tomcatdemo.service.UserService;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 设置请求编码（对于POST请求有效，GET请求需要配置Tomcat server.xml）
        req.setCharacterEncoding("UTF-8");
        // 设置响应编码
        resp.setCharacterEncoding("UTF-8");
        // 关键：设置响应内容类型和字符编码
        resp.setContentType("text/html;charset=UTF-8");

        String userName = req.getParameter("username");
        String password = req.getParameter("password");
        System.out.println("接收到的登录请求 - 用户名：" + userName);

        // 使用数据库验证用户登录
        Map<String, Object> userInfo = UserService.authenticateUser(userName, password);

        if (userInfo != null) {
            // 登录成功，将用户信息存储到session中
            req.getSession().setAttribute("username", userInfo.get("username"));
            req.getSession().setAttribute("nickname", userInfo.get("nickname"));
            req.getSession().setAttribute("userId", userInfo.get("id"));
            req.getSession().setAttribute("userInfo", userInfo);
            req.getSession().setAttribute("loginTime", new java.util.Date());

            System.out.println("用户登录成功：" + userInfo.get("username") + " (ID: " + userInfo.get("id") + ")");

            // 重定向到留言板
            resp.sendRedirect(req.getContextPath() + "/messageboard.jsp");
        } else {
            // 登录失败，设置错误信息并转发回登录页面
            System.out.println("用户登录失败：" + userName);
            req.setAttribute("errorMessage", "用户名或密码错误，请重新输入！");
            req.setAttribute("username", userName); // 保留用户名，避免重新输入
            RequestDispatcher dispatcher = req.getRequestDispatcher("/login.jsp");
            dispatcher.forward(req, resp);
        }
    }
}

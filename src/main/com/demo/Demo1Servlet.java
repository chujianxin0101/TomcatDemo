package main.com.demo;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;

@WebServlet("/login")
public class Demo1Servlet extends HttpServlet {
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
        System.out.println("接收到的用户名：" + userName + ", 密码为：" + password);

        if ("admin".equals(userName) && "123456".equals(password)) {
            // 登录成功，将用户信息存储到session中，然后重定向到留言板
            req.getSession().setAttribute("username", userName);
            req.getSession().setAttribute("loginTime", new java.util.Date());
            resp.sendRedirect(req.getContextPath() + "/messageboard.jsp");
        } else {
            // 登录失败，设置错误信息并转发回登录页面
            req.setAttribute("errorMessage", "账户名或密码错误，请重新输入！");
            req.setAttribute("username", userName); // 保留用户名，避免重新输入
            RequestDispatcher dispatcher = req.getRequestDispatcher("/login.jsp");
            dispatcher.forward(req, resp);
        }
    }
}

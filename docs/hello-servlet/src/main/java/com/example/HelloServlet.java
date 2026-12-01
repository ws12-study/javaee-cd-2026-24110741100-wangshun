package com.example;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

// 注解映射：访问 /hello 时由本类处理
@WebServlet("/hello1")
public class HelloServlet extends HttpServlet {

    // 初始化方法：Servlet 第一次被创建时调用一次
    @Override
    public void init() throws ServletException {
        System.out.println("[HelloServlet] init() 被调用，Servlet 初始化");
    }

    // service 方法：每次请求都会经过，再分发到 doGet/doPost
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        System.out.println("[HelloServlet] service() 被调用，收到一次请求");
        super.service(req, resp); // 必须调用，否则 doGet 不会执行
    }

    // 处理 GET 请求
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 先设置响应内容类型和字符编码，防止中文乱码
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");

        // 读取可选请求参数 name
        String name = request.getParameter("name");
        if (name == null || name.isEmpty()) {
            name = "访客";
        }

        // 当前服务器时间
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        PrintWriter out = response.getWriter();
        out.println("<html><body>");
        out.println("<h2>你好，" + name + "！欢迎访问 HelloServlet</h2>");
        out.println("<p>服务器当前时间：" + now + "</p>");
        out.println("<p>本项目基于 JavaEE8 / javax.*，未使用 JakartaEE。</p>");
        out.println("</body></html>");
    }

    // 销毁方法：Tomcat 关闭时调用一次
    @Override
    public void destroy() {
        System.out.println("[HelloServlet] destroy() 被调用，Servlet 销毁");
    }
}

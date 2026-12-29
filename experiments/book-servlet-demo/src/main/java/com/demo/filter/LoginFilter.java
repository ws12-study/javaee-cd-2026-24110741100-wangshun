package com.demo.filter;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(filterName = "LoginFilter", urlPatterns = {"/bookList"})
public class LoginFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String uri = req.getRequestURI();
        //放行登录相关
        if(uri.contains("/login") || uri.contains("/login.jsp")){
            chain.doFilter(request,response);
            return;
        }
        HttpSession session = req.getSession();
        Object user = session.getAttribute("loginUser");
        if(user == null){
            resp.sendRedirect("login");
            return;
        }
        chain.doFilter(request,response);
    }
    @Override public void init(FilterConfig filterConfig) {}
    @Override public void destroy() {}
}

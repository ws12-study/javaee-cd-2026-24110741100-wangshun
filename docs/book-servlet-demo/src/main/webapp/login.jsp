<%--
  Created by IntelliJ IDEA.
  User: LX
  Date: 2026/11/24
  Time: 17:23
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<html>
<head>
    <title>登录</title>
</head>
<body>
<h3>用户登录</h3>
<p style="color:red">${msg}</p>
<form action="${pageContext.request.contextPath}/login" method="post">
    账号：<input type="text" name="username"><br>
    密码：<input type="password" name="password"><br>
    <input type="submit" value="登录">
</form>
</body>
</html>

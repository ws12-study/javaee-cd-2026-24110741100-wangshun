<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>图书列表</title>
</head>
<body>
<div>欢迎：${loginUser.username} <a href="${pageContext.request.contextPath}/logout">注销</a></div>
<h3>新增图书</h3>
<p style="color:red">${msg}</p>
<form action="${pageContext.request.contextPath}/bookList" method="post">
    书名：<input type="text" name="bookName"><br>
    作者：<input type="text" name="author"><br>
    <input type="submit" value="提交新增">
</form>

<h3>图书列表</h3>
<table border="1">
    <tr>
        <th>ID</th>
        <th>书名</th>
        <th>作者</th>
        <th>创建时间</th>
    </tr>
    <c:forEach items="${bookList}" var="book">
        <tr>
            <td>${book.id}</td>
            <td>${book.bookName}</td>
            <td>${book.author}</td>
            <td>${book.createTime}</td>
        </tr>
    </c:forEach>
</table>
</body>
</html>

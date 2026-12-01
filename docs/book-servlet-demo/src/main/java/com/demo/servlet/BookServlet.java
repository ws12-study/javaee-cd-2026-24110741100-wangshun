package com.demo.servlet;

import com.demo.entity.Book;
import com.demo.service.BookService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/bookList")
public class BookServlet extends HttpServlet {
    private final BookService bookService = new BookService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 这里改成 findAll()，和你Service保持一致
        List<Book> list = bookService.findAll();
        request.setAttribute("bookList", list);
        request.getRequestDispatcher("/bookList.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String bookName = request.getParameter("bookName");
        String author = request.getParameter("author");
        Book book = new Book();
        book.setBookName(bookName);
        book.setAuthor(author);
        // 接收service返回消息
        String resMsg = bookService.addBook(book);
        if("success".equals(resMsg)){
            response.sendRedirect("bookList");
        }else{
            request.setAttribute("msg",resMsg);
            request.getRequestDispatcher("/bookList.jsp").forward(request,response);
        }
    }
}

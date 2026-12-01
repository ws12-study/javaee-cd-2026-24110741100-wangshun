package com.demo.service;

import com.demo.dao.BookDAO;
import com.demo.entity.Book;
import java.util.List;

public class BookService {
    private BookDAO bookDAO = new BookDAO();

    // 查询全部
    public List<Book> findAll(){
        return bookDAO.listAll();
    }

    // 新增，业务校验：图书名称不能为空、不能全空格
    public String addBook(Book book){
        String bookName = book.getBookName();
        if(bookName == null || bookName.trim().length() == 0){
            return "图书名称不能为空！";
        }
        int row = bookDAO.add(book);
        if(row > 0){
            return "success";
        }else{
            return "新增失败，数据库异常";
        }
    }
}

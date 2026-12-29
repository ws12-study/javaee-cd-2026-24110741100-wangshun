package com.demo.entity;
import java.util.Date;

public class Book {
    private Integer id;
    private String bookName;
    private String author;
    private Date createTime;

    public Book(){}
    public Book(String bookName, String author){
        this.bookName = bookName;
        this.author = author;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getBookName() { return bookName; }
    public void setBookName(String bookName) { this.bookName = bookName; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}

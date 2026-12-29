-- 先创建数据库
CREATE DATABASE IF NOT EXISTS book_db DEFAULT CHARACTER SET utf8mb4;
USE book_db;

-- 创建图书表
CREATE TABLE book (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    book_name VARCHAR(100) NOT NULL COMMENT '图书名称',
    author VARCHAR(50) NOT NULL COMMENT '作者',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入2条测试数据
INSERT INTO book(book_name,author) VALUES ('Java编程思想','Bruce'),('Servlet实战','张三');

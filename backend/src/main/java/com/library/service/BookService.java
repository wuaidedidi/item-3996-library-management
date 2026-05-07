package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.entity.Book;

import java.util.List;

public interface BookService {

    IPage<Book> listBooks(int page, int size, String keyword, String category, Integer status);

    Book getBookById(Long id);

    void createBook(Book book);

    void updateBook(Long id, Book book);

    void deleteBook(Long id);

    List<String> getCategories();
}

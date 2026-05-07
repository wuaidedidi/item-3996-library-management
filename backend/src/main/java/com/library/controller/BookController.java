package com.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.entity.Book;
import com.library.exception.BusinessException;
import com.library.service.BookService;
import com.library.util.Result;
import com.library.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookService bookService;

    @GetMapping
    public Result<IPage<Book>> listBooks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status) {
        return Result.success(bookService.listBooks(page, size, keyword, category, status));
    }

    @GetMapping("/{id}")
    public Result<Book> getBookById(@PathVariable Long id) {
        return Result.success(bookService.getBookById(id));
    }

    @PostMapping
    public Result<Void> createBook(@RequestBody Book book) {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限执行此操作");
        }
        bookService.createBook(book);
        return Result.success("图书添加成功", null);
    }

    @PutMapping("/{id}")
    public Result<Void> updateBook(@PathVariable Long id, @RequestBody Book book) {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限执行此操作");
        }
        bookService.updateBook(id, book);
        return Result.success("图书更新成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteBook(@PathVariable Long id) {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限执行此操作");
        }
        bookService.deleteBook(id);
        return Result.success("图书删除成功", null);
    }

    @GetMapping("/categories")
    public Result<List<String>> getCategories() {
        return Result.success(bookService.getCategories());
    }
}

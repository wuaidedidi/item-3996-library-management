package com.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.entity.BorrowRecord;
import com.library.exception.BusinessException;
import com.library.service.BorrowService;
import com.library.util.Result;
import com.library.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/borrows")
public class BorrowController {

    @Autowired
    private BorrowService borrowService;

    @PostMapping
    public Result<Void> borrowBook(@RequestBody Map<String, Long> body) {
        Long bookId = body.get("bookId");
        if (bookId == null) {
            throw new BusinessException("图书ID不能为空");
        }
        borrowService.borrowBook(bookId);
        return Result.success("借阅成功", null);
    }

    @PutMapping("/{id}/return")
    public Result<Void> returnBook(@PathVariable Long id) {
        borrowService.returnBook(id);
        return Result.success("归还成功", null);
    }

    @GetMapping
    public Result<IPage<BorrowRecord>> listBorrowRecords(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限访问");
        }
        return Result.success(borrowService.listBorrowRecords(page, size, status, keyword));
    }

    @GetMapping("/my")
    public Result<IPage<BorrowRecord>> listMyBorrowRecords(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        return Result.success(borrowService.listMyBorrowRecords(page, size, status));
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getDashboardStats() {
        return Result.success(borrowService.getDashboardStats());
    }
}

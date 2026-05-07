package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.entity.BorrowRecord;

import java.util.Map;

public interface BorrowService {

    void borrowBook(Long bookId);

    void returnBook(Long recordId);

    IPage<BorrowRecord> listBorrowRecords(int page, int size, String status, String keyword);

    IPage<BorrowRecord> listMyBorrowRecords(int page, int size, String status);

    Map<String, Object> getDashboardStats();
}

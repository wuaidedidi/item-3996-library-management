package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.User;
import com.library.exception.BusinessException;
import com.library.mapper.BookMapper;
import com.library.mapper.BorrowRecordMapper;
import com.library.mapper.UserMapper;
import com.library.service.BorrowService;
import com.library.util.UserContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class BorrowServiceImpl implements BorrowService {

    private static final Logger log = LoggerFactory.getLogger(BorrowServiceImpl.class);

    private static final int MAX_BORROW_DAYS = 30;
    private static final int MAX_BORROW_COUNT = 5;

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public void borrowBook(Long bookId) {
        Long userId = UserContext.getUserId();

        LambdaQueryWrapper<BorrowRecord> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(BorrowRecord::getUserId, userId).eq(BorrowRecord::getStatus, "BORROWED");
        Long currentBorrows = borrowRecordMapper.selectCount(countWrapper);
        if (currentBorrows >= MAX_BORROW_COUNT) {
            throw new BusinessException("最多同时借阅 " + MAX_BORROW_COUNT + " 本图书");
        }

        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        if (book.getStatus() == 0) {
            throw new BusinessException("该图书已下架");
        }
        if (book.getAvailableCount() <= 0) {
            throw new BusinessException("该图书暂无可借库存");
        }

        LambdaQueryWrapper<BorrowRecord> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(BorrowRecord::getUserId, userId)
                .eq(BorrowRecord::getBookId, bookId)
                .eq(BorrowRecord::getStatus, "BORROWED");
        if (borrowRecordMapper.selectCount(existWrapper) > 0) {
            throw new BusinessException("您已借阅该图书，请勿重复借阅");
        }

        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(bookId);
        record.setBorrowDate(LocalDateTime.now());
        record.setDueDate(LocalDateTime.now().plusDays(MAX_BORROW_DAYS));
        record.setStatus("BORROWED");
        borrowRecordMapper.insert(record);

        book.setAvailableCount(book.getAvailableCount() - 1);
        bookMapper.updateById(book);

        log.info("借阅成功: userId={}, bookId={}, dueDate={}", userId, bookId, record.getDueDate());
    }

    @Override
    @Transactional
    public void returnBook(Long recordId) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("借阅记录不存在");
        }

        Long currentUserId = UserContext.getUserId();
        if (!UserContext.isAdmin() && !record.getUserId().equals(currentUserId)) {
            throw new BusinessException(403, "无权操作此借阅记录");
        }

        if (!"BORROWED".equals(record.getStatus())) {
            throw new BusinessException("该图书已归还");
        }

        record.setReturnDate(LocalDateTime.now());
        record.setStatus("RETURNED");
        borrowRecordMapper.updateById(record);

        Book book = bookMapper.selectById(record.getBookId());
        if (book != null) {
            book.setAvailableCount(book.getAvailableCount() + 1);
            bookMapper.updateById(book);
        }

        log.info("归还成功: recordId={}, userId={}, bookId={}", recordId, record.getUserId(), record.getBookId());
    }

    @Override
    public IPage<BorrowRecord> listBorrowRecords(int page, int size, String status, String keyword) {
        return borrowRecordMapper.selectBorrowPage(
                new Page<>(page, size), null, status, keyword);
    }

    @Override
    public IPage<BorrowRecord> listMyBorrowRecords(int page, int size, String status) {
        Long userId = UserContext.getUserId();
        return borrowRecordMapper.selectBorrowPage(
                new Page<>(page, size), userId, status, null);
    }

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalBooks", bookMapper.selectCount(null));

        LambdaQueryWrapper<Book> availableWrapper = new LambdaQueryWrapper<>();
        availableWrapper.eq(Book::getStatus, 1);
        stats.put("availableBooks", bookMapper.selectCount(availableWrapper));

        stats.put("totalUsers", userMapper.selectCount(null));

        LambdaQueryWrapper<BorrowRecord> borrowedWrapper = new LambdaQueryWrapper<>();
        borrowedWrapper.eq(BorrowRecord::getStatus, "BORROWED");
        stats.put("borrowedCount", borrowRecordMapper.selectCount(borrowedWrapper));

        LambdaQueryWrapper<BorrowRecord> overdueWrapper = new LambdaQueryWrapper<>();
        overdueWrapper.eq(BorrowRecord::getStatus, "BORROWED")
                .lt(BorrowRecord::getDueDate, LocalDateTime.now());
        stats.put("overdueCount", borrowRecordMapper.selectCount(overdueWrapper));

        LambdaQueryWrapper<BorrowRecord> todayWrapper = new LambdaQueryWrapper<>();
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        todayWrapper.ge(BorrowRecord::getBorrowDate, todayStart);
        stats.put("todayBorrows", borrowRecordMapper.selectCount(todayWrapper));

        return stats;
    }
}

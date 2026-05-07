package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.exception.BusinessException;
import com.library.mapper.BookMapper;
import com.library.mapper.BorrowRecordMapper;
import com.library.service.BookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookServiceImpl implements BookService {

    private static final Logger log = LoggerFactory.getLogger(BookServiceImpl.class);

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    @Override
    public IPage<Book> listBooks(int page, int size, String keyword, String category, Integer status) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Book::getTitle, keyword)
                    .or().like(Book::getAuthor, keyword)
                    .or().like(Book::getIsbn, keyword));
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(Book::getCategory, category);
        }
        if (status != null) {
            wrapper.eq(Book::getStatus, status);
        }
        wrapper.orderByDesc(Book::getCreatedAt);
        return bookMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public Book getBookById(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        return book;
    }

    @Override
    public void createBook(Book book) {
        if (StringUtils.hasText(book.getIsbn())) {
            LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Book::getIsbn, book.getIsbn());
            if (bookMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("ISBN已存在");
            }
        }
        if (book.getAvailableCount() == null) {
            book.setAvailableCount(book.getTotalCount());
        }
        if (book.getStatus() == null) {
            book.setStatus(1);
        }
        bookMapper.insert(book);
        log.info("图书创建成功: {}", book.getTitle());
    }

    @Override
    public void updateBook(Long id, Book book) {
        Book existing = bookMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("图书不存在");
        }

        if (StringUtils.hasText(book.getIsbn()) && !book.getIsbn().equals(existing.getIsbn())) {
            LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Book::getIsbn, book.getIsbn()).ne(Book::getId, id);
            if (bookMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("ISBN已存在");
            }
        }

        book.setId(id);

        if (book.getTotalCount() != null) {
            int borrowed = existing.getTotalCount() - existing.getAvailableCount();
            int newAvailable = book.getTotalCount() - borrowed;
            if (newAvailable < 0) {
                throw new BusinessException("总数量不能少于已借出数量（" + borrowed + "本）");
            }
            book.setAvailableCount(newAvailable);
        }

        bookMapper.updateById(book);
        log.info("图书更新成功: bookId={}", id);
    }

    @Override
    public void deleteBook(Long id) {
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BorrowRecord::getBookId, id).eq(BorrowRecord::getStatus, "BORROWED");
        Long borrowCount = borrowRecordMapper.selectCount(wrapper);
        if (borrowCount > 0) {
            throw new BusinessException("该图书有 " + borrowCount + " 本未归还，无法删除");
        }

        bookMapper.deleteById(id);
        log.info("图书删除: bookId={}", id);
    }

    @Override
    public List<String> getCategories() {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Book::getCategory).groupBy(Book::getCategory);
        return bookMapper.selectList(wrapper).stream()
                .map(Book::getCategory)
                .filter(StringUtils::hasText)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
}

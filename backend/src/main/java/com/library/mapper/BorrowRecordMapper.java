package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.entity.BorrowRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

    @Select("<script>" +
            "SELECT br.*, b.title AS book_title, b.author AS book_author, b.isbn AS book_isbn, " +
            "u.username, u.nickname " +
            "FROM borrow_records br " +
            "LEFT JOIN books b ON br.book_id = b.id " +
            "LEFT JOIN users u ON br.user_id = u.id " +
            "<where>" +
            "<if test='userId != null'> AND br.user_id = #{userId}</if>" +
            "<if test='status != null and status != \"\"'> AND br.status = #{status}</if>" +
            "<if test='keyword != null and keyword != \"\"'> AND (b.title LIKE CONCAT('%',#{keyword},'%') OR u.username LIKE CONCAT('%',#{keyword},'%'))</if>" +
            "</where>" +
            " ORDER BY br.created_at DESC" +
            "</script>")
    IPage<BorrowRecord> selectBorrowPage(Page<BorrowRecord> page,
                                          @Param("userId") Long userId,
                                          @Param("status") String status,
                                          @Param("keyword") String keyword);
}

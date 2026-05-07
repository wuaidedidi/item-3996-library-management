SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS library CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE library;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt)',
    nickname VARCHAR(100) COMMENT '昵称',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN/USER',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    avatar VARCHAR(255) COMMENT '头像URL',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 图书表
CREATE TABLE IF NOT EXISTS books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) COMMENT 'ISBN',
    title VARCHAR(255) NOT NULL COMMENT '书名',
    author VARCHAR(100) COMMENT '作者',
    publisher VARCHAR(100) COMMENT '出版社',
    publish_date DATE COMMENT '出版日期',
    category VARCHAR(50) COMMENT '分类',
    description TEXT COMMENT '简介',
    cover_url VARCHAR(255) COMMENT '封面URL',
    total_count INT NOT NULL DEFAULT 1 COMMENT '总数量',
    available_count INT NOT NULL DEFAULT 1 COMMENT '可借数量',
    location VARCHAR(100) COMMENT '馆藏位置',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-下架 1-上架',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书表';

-- 借阅记录表
CREATE TABLE IF NOT EXISTS borrow_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    borrow_date DATETIME NOT NULL COMMENT '借阅日期',
    due_date DATETIME NOT NULL COMMENT '应还日期',
    return_date DATETIME COMMENT '实际归还日期',
    status VARCHAR(20) NOT NULL DEFAULT 'BORROWED' COMMENT '状态: BORROWED/RETURNED/OVERDUE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_book_id (book_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='借阅记录表';

-- ===================== 初始数据 =====================

-- 管理员账号 (密码由DataInitializer在应用启动时用BCrypt重新加密)
INSERT INTO users (username, password, nickname, email, phone, role, status) VALUES
('admin', 'PLACEHOLDER_WILL_BE_SET_BY_APP', '系统管理员', 'admin@library.edu.cn', '13800000001', 'ADMIN', 1),
('zhangsan', 'PLACEHOLDER_WILL_BE_SET_BY_APP', '张三', 'zhangsan@stu.edu.cn', '13800000002', 'USER', 1),
('lisi', 'PLACEHOLDER_WILL_BE_SET_BY_APP', '李四', 'lisi@stu.edu.cn', '13800000003', 'USER', 1);

-- 图书数据
INSERT INTO books (isbn, title, author, publisher, publish_date, category, description, total_count, available_count, location, status) VALUES
('978-7-111-40701-0', '数据结构与算法分析', '马克·艾伦·维斯', '机械工业出版社', '2019-01-01', '计算机科学', '本书是数据结构和算法分析的经典教材，全面介绍了各种常用数据结构和算法的设计与分析方法。', 5, 5, 'A区-1层-01架', 1),
('978-7-115-52148-4', 'Java核心技术 卷I', '凯·S·霍斯特曼', '人民邮电出版社', '2020-03-01', '计算机科学', 'Java领域最有影响力和价值的著作之一，全面覆盖Java SE核心技术。', 3, 3, 'A区-1层-02架', 1),
('978-7-111-63649-6', '深入理解计算机系统', '兰德尔·E·布莱恩特', '机械工业出版社', '2021-06-01', '计算机科学', '从程序员的视角详细阐述计算机系统的本质概念，帮助程序员更好地编写高效程序。', 4, 4, 'A区-1层-03架', 1),
('978-7-302-51340-9', '计算机网络：自顶向下方法', '詹姆斯·F·库罗斯', '清华大学出版社', '2019-09-01', '计算机科学', '采用自顶向下方法讲授计算机网络原理，突出应用层协议和编程。', 3, 3, 'A区-1层-04架', 1),
('978-7-115-47858-8', 'Python编程：从入门到实践', '埃里克·马瑟斯', '人民邮电出版社', '2020-10-01', '计算机科学', '一本全面的Python编程入门书籍，适合零基础学习者。', 6, 6, 'A区-2层-01架', 1),
('978-7-020-00220-1', '红楼梦', '曹雪芹', '人民文学出版社', '2008-07-01', '文学', '中国古典四大名著之一，以贾宝玉、林黛玉、薛宝钗的爱情故事为主线。', 4, 4, 'B区-1层-01架', 1),
('978-7-020-00221-8', '西游记', '吴承恩', '人民文学出版社', '2010-05-01', '文学', '中国古典四大名著之一，讲述唐僧师徒四人西天取经的故事。', 3, 3, 'B区-1层-02架', 1),
('978-7-020-00222-5', '三国演义', '罗贯中', '人民文学出版社', '2009-03-01', '文学', '中国古典四大名著之一，描写了三国时期的历史故事。', 3, 3, 'B区-1层-03架', 1),
('978-7-020-00223-2', '水浒传', '施耐庵', '人民文学出版社', '2011-01-01', '文学', '中国古典四大名著之一，描写了北宋末年梁山好汉的故事。', 3, 3, 'B区-1层-04架', 1),
('978-7-500-60100-1', '活着', '余华', '作家出版社', '2012-08-01', '文学', '讲述了一个人历尽世间沧桑和磨难的一生，是余华的代表作。', 5, 5, 'B区-2层-01架', 1),
('978-7-040-39666-2', '高等数学（上册）', '同济大学数学系', '高等教育出版社', '2014-07-01', '数学', '高等院校理工科专业的通用数学教材，经典权威。', 8, 8, 'C区-1层-01架', 1),
('978-7-040-39667-9', '高等数学（下册）', '同济大学数学系', '高等教育出版社', '2014-07-01', '数学', '高等数学下册，涵盖多元函数微积分、级数等内容。', 8, 8, 'C区-1层-02架', 1),
('978-7-040-44955-0', '线性代数', '同济大学数学系', '高等教育出版社', '2014-06-01', '数学', '高等院校线性代数课程的经典教材。', 6, 6, 'C区-1层-03架', 1),
('978-7-040-23823-7', '概率论与数理统计', '浙江大学', '高等教育出版社', '2008-06-01', '数学', '高等院校概率论与数理统计课程教材。', 5, 5, 'C区-1层-04架', 1),
('978-7-302-44448-1', '大学物理学', '张三慧', '清华大学出版社', '2018-09-01', '物理', '一本系统全面的大学物理教材，涵盖力学、电磁学等核心内容。', 4, 4, 'C区-2层-01架', 1),
('978-7-100-16028-5', '经济学原理：微观经济学', '曼昆', '商务印书馆', '2015-05-01', '经济学', '全球最受欢迎的经济学入门教材之一。', 4, 4, 'D区-1层-01架', 1),
('978-7-100-16029-2', '经济学原理：宏观经济学', '曼昆', '商务印书馆', '2015-05-01', '经济学', '全球最受欢迎的宏观经济学入门教材。', 4, 4, 'D区-1层-02架', 1),
('978-7-300-21148-4', '管理学', '斯蒂芬·P·罗宾斯', '中国人民大学出版社', '2017-01-01', '管理学', '管理学领域的经典教材，全面介绍管理学基本理论与实践。', 3, 3, 'D区-2层-01架', 1),
('978-7-513-33298-0', '人类简史', '尤瓦尔·赫拉利', '中信出版社', '2017-02-01', '历史', '从认知革命到科学革命，全面梳理人类历史发展的脉络。', 4, 4, 'E区-1层-01架', 1),
('978-7-508-64984-2', '时间简史', '史蒂芬·霍金', '湖南科学技术出版社', '2015-04-01', '科普', '一部将宇宙学前沿最新理论讲述给普通读者的科普经典。', 3, 3, 'E区-1层-02架', 1);

-- 预置一些借阅记录
INSERT INTO borrow_records (user_id, book_id, borrow_date, due_date, return_date, status) VALUES
(2, 1, '2024-12-01 10:00:00', '2024-12-31 10:00:00', '2024-12-20 14:30:00', 'RETURNED'),
(2, 6, '2024-12-15 09:00:00', '2025-01-14 09:00:00', '2025-01-10 11:00:00', 'RETURNED'),
(3, 2, '2025-01-05 14:00:00', '2025-02-04 14:00:00', '2025-01-28 16:00:00', 'RETURNED'),
(2, 5, '2025-02-01 10:00:00', '2025-03-03 10:00:00', NULL, 'BORROWED'),
(3, 11, '2025-02-10 08:30:00', '2025-03-12 08:30:00', NULL, 'BORROWED');

-- 更新借出图书的可用数量
UPDATE books SET available_count = available_count - 1 WHERE id = 5;
UPDATE books SET available_count = available_count - 1 WHERE id = 11;

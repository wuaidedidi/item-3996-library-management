package com.library.init;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.entity.User;
import com.library.mapper.UserMapper;
import com.library.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UserMapper userMapper;

    @Override
    public void run(String... args) {
        fixAdminPassword("admin", "123456");
        fixAdminPassword("zhangsan", "123456");
        fixAdminPassword("lisi", "123456");
        log.info("数据初始化检查完成");
    }

    private void fixAdminPassword(String username, String rawPassword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(wrapper);
        if (user != null && !PasswordUtil.matches(rawPassword, user.getPassword())) {
            user.setPassword(PasswordUtil.encode(rawPassword));
            userMapper.updateById(user);
            log.info("已修复用户 {} 的密码", username);
        }
    }
}

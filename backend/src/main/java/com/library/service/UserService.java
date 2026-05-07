package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.dto.*;
import com.library.entity.User;

import java.util.Map;

public interface UserService {

    Map<String, Object> login(LoginRequest request);

    void register(RegisterRequest request);

    IPage<User> listUsers(int page, int size, String keyword, String role, Integer status);

    User getUserById(Long id);

    User getCurrentUser();

    void updateUser(Long id, UserUpdateRequest request);

    void updateUserRole(Long id, String role);

    void updateUserStatus(Long id, Integer status);

    void changePassword(PasswordChangeRequest request);

    void deleteUser(Long id);

    Map<String, Object> getStats();
}

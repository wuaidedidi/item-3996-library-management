package com.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.dto.PasswordChangeRequest;
import com.library.dto.UserUpdateRequest;
import com.library.entity.User;
import com.library.exception.BusinessException;
import com.library.service.UserService;
import com.library.util.Result;
import com.library.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public Result<IPage<User>> listUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status) {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限访问");
        }
        return Result.success(userService.listUsers(page, size, keyword, role, status));
    }

    @GetMapping("/me")
    public Result<User> getCurrentUser() {
        return Result.success(userService.getCurrentUser());
    }

    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        return Result.success(userService.getUserById(id));
    }

    @PutMapping("/me")
    public Result<User> updateCurrentUser(@Valid @RequestBody UserUpdateRequest request) {
        Long userId = UserContext.getUserId();
        userService.updateUser(userId, request);
        return Result.success("更新成功", userService.getUserById(userId));
    }

    @PutMapping("/{id}/role")
    public Result<Void> updateUserRole(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String role = body.get("role");
        if (role == null || (!role.equals("ADMIN") && !role.equals("USER"))) {
            throw new BusinessException("角色参数无效");
        }
        userService.updateUserRole(id, role);
        return Result.success("角色更新成功", null);
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态参数无效");
        }
        userService.updateUserStatus(id, status);
        return Result.success("状态更新成功", null);
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordChangeRequest request) {
        userService.changePassword(request);
        return Result.success("密码修改成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限执行此操作");
        }
        userService.deleteUser(id);
        return Result.success("删除成功", null);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        return Result.success(userService.getStats());
    }
}

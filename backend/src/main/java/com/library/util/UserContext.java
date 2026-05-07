package com.library.util;

import java.util.HashMap;
import java.util.Map;

public class UserContext {

    private static final ThreadLocal<Map<String, Object>> CONTEXT = ThreadLocal.withInitial(HashMap::new);

    public static void setUserId(Long userId) {
        CONTEXT.get().put("userId", userId);
    }

    public static Long getUserId() {
        Object val = CONTEXT.get().get("userId");
        return val != null ? (Long) val : null;
    }

    public static void setUsername(String username) {
        CONTEXT.get().put("username", username);
    }

    public static String getUsername() {
        return (String) CONTEXT.get().get("username");
    }

    public static void setRole(String role) {
        CONTEXT.get().put("role", role);
    }

    public static String getRole() {
        return (String) CONTEXT.get().get("role");
    }

    public static boolean isAdmin() {
        return "ADMIN".equals(getRole());
    }

    public static void clear() {
        CONTEXT.remove();
    }
}

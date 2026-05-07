package com.library.dto;

import lombok.Data;
import javax.validation.constraints.Pattern;

@Data
public class UserUpdateRequest {

    private String nickname;

    @Pattern(regexp = "^$|^[\\w.-]+@[\\w.-]+\\.\\w{2,}$", message = "邮箱格式不正确")
    private String email;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    private String avatar;
}

package com.p3r.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 登录请求体
 * <p>
 * 这里刻意只校验"非空"，不校验长度和格式：
 * 登录时提示"用户名格式不对"会泄露信息——攻击者能借此判断哪些用户名存在。
 */
@Data
public class LoginDTO {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

}

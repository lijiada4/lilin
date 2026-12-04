package com.p3r.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 注册请求体 —— 前端 POST /api/user/register 时传上来的 JSON
 * <p>
 * 这些校验注解要配合 Controller 方法参数上的 @Valid 才会生效，
 * 校验不通过会抛 MethodArgumentNotValidException，由全局异常处理器统一转成 R 返回。
 */
@Data
public class RegisterDTO {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度需在 3~20 个字符之间")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字和下划线")
    private String username;

    /**
     * 存库前会用 BCrypt 加密。
     * 长度上限 20 是有意的：BCrypt 算法只认前 72 个字节，
     * 超过部分会被悄悄截断，与其留个隐患不如直接限制掉。
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度需在 6~20 个字符之间")
    private String password;

    @NotBlank(message = "昵称不能为空")
    @Size(max = 12, message = "昵称最多 12 个字符")
    private String nickname;

}

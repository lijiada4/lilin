package com.p3r.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 发表留言的请求体
 */
@Data
public class MessageAddDTO {

    /**
     * @NotBlank 会拒绝全是空格的字符串。
     * <p>
     * Service 里还要再 trim 一次：@Size 是拿**原始字符串**算长度的，
     * 用户输入 100 个字符再补 50 个空格，照样能通过校验，
     * 所以校验归校验，存库前该规整还得规整。
     */
    @NotBlank(message = "留言内容不能为空")
    @Size(max = 100, message = "留言最多 100 字")
    private String content;

}

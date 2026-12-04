package com.p3r.dto;

import lombok.Data;

/**
 * 返回给前端的用户信息
 * <p>
 * 专门定义这个类而不是直接返回 User 实体，就是为了只暴露该暴露的字段——
 * 密码密文、注册时间这些东西前端根本用不上，没必要给。
 */
@Data
public class UserVO {

    private Long id;

    private String username;

    private String nickname;

    /** USER / ADMIN，前端据此决定显不显示后台管理入口 */
    private String role;

}

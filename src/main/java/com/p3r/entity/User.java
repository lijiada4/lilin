package com.p3r.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户 —— 对应数据库 user 表
 */
@Data
@TableName("user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID，主键，由数据库 AUTO_INCREMENT 生成 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录名（唯一） */
    private String username;

    /**
     * 密码密文（BCrypt）。
     * <p>
     * 加 @JsonIgnore 是保险：万一以后有人图省事直接 return user 而不是 return UserVO，
     * 这个字段也不会被序列化进 JSON。
     */
    @JsonIgnore
    private String password;

    /** 显示昵称 */
    private String nickname;

    /** 角色：USER 普通用户 / ADMIN 管理员 */
    private String role;

    /** 注册时间 */
    private LocalDateTime createTime;

}

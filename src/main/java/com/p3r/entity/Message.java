package com.p3r.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 留言 —— 对应数据库 message 表
 */
@Data
@TableName("message")
public class Message implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 留言ID，主键，由数据库 AUTO_INCREMENT 生成 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 作者用户ID */
    private Long userId;

    /** 作者昵称（冗余存一份，列表展示时就不用再关联查 user 表了） */
    private String nickname;

    /** 留言内容 */
    private String content;

    /** 留言时间 */
    private LocalDateTime createTime;

}

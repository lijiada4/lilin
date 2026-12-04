package com.p3r.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 收藏 —— 对应数据库 favorite 表
 * <p>
 * 歌曲和角色共用一张表，用 type 区分：SONG / CHARACTER。
 */
@Data
@TableName("favorite")
public class Favorite implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 收藏ID，主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 收藏人（user.id） */
    private Long userId;

    /** 类型：SONG 歌曲 / CHARACTER 角色 */
    private String type;

    /** 被收藏对象的ID（music.id 或 character_info.id） */
    private Long targetId;

    /** 收藏时间 */
    private LocalDateTime createTime;

}

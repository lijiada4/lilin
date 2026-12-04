package com.p3r.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 返回给前端的一条收藏（已带上被收藏对象的信息）
 */
@Data
public class FavoriteVO {

    /** 收藏记录ID */
    private Long id;

    /** SONG / CHARACTER */
    private String type;

    /** 被收藏对象ID */
    private Long targetId;

    /** 角色名或歌曲名 */
    private String title;

    /** 角色：阿尔卡那/代号；歌曲：歌手 */
    private String subtitle;

    /** 角色立绘；歌曲没有图，前端用占位样式 */
    private String imageUrl;

    /** 收藏时间 */
    private LocalDateTime createTime;

}

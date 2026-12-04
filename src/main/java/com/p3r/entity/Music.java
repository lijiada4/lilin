package com.p3r.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 歌曲 —— 对应数据库 music 表
 */
@Data
@TableName("music")
public class Music implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 歌曲ID，主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 歌曲名 */
    private String title;

    /** 歌手 / 来源 */
    private String artist;

    /** 音频路径（static 下的相对路径） */
    private String filePath;

    /** 简介 */
    private String description;

    /** 显示顺序，越小越靠前 */
    private Integer sort;

    /** 创建时间 */
    private LocalDateTime createTime;

}

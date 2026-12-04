package com.p3r.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 角色图鉴 —— 对应数据库 character_info 表
 */
@Data
@TableName("character_info")
public class CharacterInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 角色ID，主键，由数据库 AUTO_INCREMENT 生成 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 角色名 */
    private String name;

    /** 英文代号，例如 Hero / Yukari */
    private String codename;

    /** 阿尔卡那，例如 愚者 / 恋人；部分角色为空 */
    private String arcana;

    /** 角色介绍 */
    private String description;

    /** 立绘路径（static 下的相对路径） */
    private String imageUrl;

    /** 显示顺序，越小越靠前 */
    private Integer sort;

    /** 创建时间 */
    private LocalDateTime createTime;

}

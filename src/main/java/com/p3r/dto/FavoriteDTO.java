package com.p3r.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 收藏 / 取消收藏的请求参数
 */
@Data
public class FavoriteDTO {

    /** SONG 歌曲 / CHARACTER 角色 */
    @NotBlank(message = "收藏类型不能为空")
    private String type;

    /** 被收藏对象的ID */
    @NotNull(message = "收藏对象不能为空")
    private Long targetId;

}

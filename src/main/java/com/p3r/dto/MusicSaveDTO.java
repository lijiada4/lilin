package com.p3r.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 后台新增 / 编辑歌曲时提交的数据
 */
@Data
public class MusicSaveDTO {

    @NotBlank(message = "歌曲名不能为空")
    @Size(max = 100, message = "歌曲名最多 100 字")
    private String title;

    @Size(max = 100, message = "歌手最多 100 字")
    private String artist;

    @NotBlank(message = "音频路径不能为空")
    @Size(max = 200, message = "音频路径最多 200 字")
    private String filePath;

    @Size(max = 500, message = "简介最多 500 字")
    private String description;

    /** 显示顺序，越小越靠前；不传按 0 处理 */
    private Integer sort;

}

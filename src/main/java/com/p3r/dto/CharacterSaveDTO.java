package com.p3r.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 后台新增 / 编辑角色时提交的数据
 */
@Data
public class CharacterSaveDTO {

    @NotBlank(message = "角色名不能为空")
    @Size(max = 50, message = "角色名最多 50 字")
    private String name;

    @Size(max = 50, message = "代号最多 50 字")
    private String codename;

    @Size(max = 50, message = "阿尔卡那最多 50 字")
    private String arcana;

    @NotBlank(message = "角色介绍不能为空")
    @Size(max = 500, message = "角色介绍最多 500 字")
    private String description;

    @Size(max = 200, message = "立绘路径最多 200 字")
    private String imageUrl;

    /** 显示顺序，越小越靠前；不传按 0 处理 */
    private Integer sort;

}

package com.p3r.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.p3r.dto.CharacterSaveDTO;
import com.p3r.entity.CharacterInfo;

/**
 * 角色图鉴业务接口
 */
public interface CharacterService {

    /**
     * 分页查询角色，支持按名字 / 代号 / 阿尔卡那模糊搜索
     *
     * @param keyword 搜索关键字；为空则查全部
     */
    Page<CharacterInfo> pageList(int page, int size, String keyword);

    /**
     * 后台新增角色
     */
    void add(CharacterSaveDTO dto);

    /**
     * 后台编辑角色
     *
     * @throws com.p3r.common.BizException 角色不存在时
     */
    void update(Long id, CharacterSaveDTO dto);

    /**
     * 后台删除角色，同时清掉指向它的收藏
     *
     * @throws com.p3r.common.BizException 角色不存在时
     */
    void delete(Long id);

}

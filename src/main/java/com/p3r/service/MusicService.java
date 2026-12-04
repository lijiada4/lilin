package com.p3r.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.p3r.dto.MusicSaveDTO;
import com.p3r.entity.Music;

/**
 * 歌曲业务接口
 */
public interface MusicService {

    /**
     * 分页查询歌曲，支持按歌名 / 歌手模糊搜索
     *
     * @param keyword 搜索关键字；为空则查全部
     */
    Page<Music> pageList(int page, int size, String keyword);

    /**
     * 后台新增歌曲
     */
    void add(MusicSaveDTO dto);

    /**
     * 后台编辑歌曲
     *
     * @throws com.p3r.common.BizException 歌曲不存在时
     */
    void update(Long id, MusicSaveDTO dto);

    /**
     * 后台删除歌曲，同时清掉指向它的收藏
     *
     * @throws com.p3r.common.BizException 歌曲不存在时
     */
    void delete(Long id);

}

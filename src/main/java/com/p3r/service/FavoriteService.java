package com.p3r.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.p3r.dto.FavoriteDTO;
import com.p3r.dto.FavoriteVO;

import java.util.List;

/**
 * 收藏业务接口
 */
public interface FavoriteService {

    /**
     * 分页查询当前用户的收藏
     *
     * @param type    SONG / CHARACTER；为空表示全部
     * @param keyword 按收藏对象的标题 / 副标题模糊搜索；为空则查全部
     */
    Page<FavoriteVO> pageList(int page, int size, String type, String keyword, Long userId);

    /**
     * 收藏一个角色或歌曲
     *
     * @throws com.p3r.common.BizException 类型非法、对象不存在、重复收藏时
     */
    void add(FavoriteDTO dto, Long userId);

    /**
     * 取消收藏（没收藏过也视为成功，方便前端重复点击）
     */
    void remove(FavoriteDTO dto, Long userId);

    /**
     * 当前用户收藏的某一类对象的ID列表，前端用来把卡片标成“已收藏”
     */
    List<Long> targetIds(String type, Long userId);

}

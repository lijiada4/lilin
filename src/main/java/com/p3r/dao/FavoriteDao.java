package com.p3r.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.p3r.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;

/**
 * 收藏 Dao
 */
@Mapper
public interface FavoriteDao extends BaseMapper<Favorite> {

}

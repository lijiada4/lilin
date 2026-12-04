package com.p3r.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.p3r.entity.Music;
import org.apache.ibatis.annotations.Mapper;

/**
 * 歌曲 Dao
 */
@Mapper
public interface MusicDao extends BaseMapper<Music> {

}

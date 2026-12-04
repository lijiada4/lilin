package com.p3r.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.p3r.entity.CharacterInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色图鉴 Dao
 */
@Mapper
public interface CharacterInfoDao extends BaseMapper<CharacterInfo> {

}

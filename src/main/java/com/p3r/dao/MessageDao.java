package com.p3r.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.p3r.entity.Message;
import org.apache.ibatis.annotations.Mapper;

/**
 * 留言 Dao
 * <p>
 * 分页查询用 BaseMapper 自带的 selectPage(Page, Wrapper)，
 * 分页插件在 config/MybatisPlusConfig 里注册。
 */
@Mapper
public interface MessageDao extends BaseMapper<Message> {

}

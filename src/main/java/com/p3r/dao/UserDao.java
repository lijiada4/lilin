package com.p3r.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.p3r.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Dao
 * <p>
 * 继承 MyBatis-Plus 的 BaseMapper 后，增删改查这些方法就白送了：
 * insert / deleteById / updateById / selectById / selectOne / selectList ...
 */
@Mapper
public interface UserDao extends BaseMapper<User> {

}

package com.p3r.service;

import com.p3r.dto.LoginDTO;
import com.p3r.dto.RegisterDTO;
import com.p3r.entity.User;

/**
 * 用户业务接口
 */
public interface UserService {

    /**
     * 注册新用户
     *
     * @throws com.p3r.common.BizException 用户名已被占用时
     */
    void register(RegisterDTO dto);

    /**
     * 登录校验
     *
     * @return 校验通过的用户（含 id / nickname，密码字段已加密）
     * @throws com.p3r.common.BizException 用户名不存在或密码错误时
     */
    User login(LoginDTO dto);

}

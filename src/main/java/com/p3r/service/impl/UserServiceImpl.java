package com.p3r.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.p3r.common.BizException;
import com.p3r.dao.UserDao;
import com.p3r.dto.LoginDTO;
import com.p3r.dto.RegisterDTO;
import com.p3r.entity.User;
import com.p3r.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 用户业务实现
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserDao userDao;

    /**
     * 密码编码器。
     * <p>
     * 为什么用 BCrypt 而不是 MD5？
     * MD5 算得飞快，攻击者拿彩虹表（常见密码 -> MD5 的对照表）就能反查出原文。
     * BCrypt 是专门为存密码设计的，它故意算得**慢**，而且每次加密都会自动生成
     * 一个随机盐混进结果里，所以同一串密码加密两次得到的密文完全不同。
     * <p>
     * 也因此，校验密码时必须用 matches()，不能"把明文再加密一次跟密文比对"。
     */
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void register(RegisterDTO dto) {
        String username = dto.getUsername().trim();

        // 先查一遍给出友好提示。但注意这**不能**替代数据库的唯一索引——
        // 两个请求同时注册同一个用户名时，这一查可能都是"不存在"。
        Long count = userDao.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (count != null && count > 0) {
            throw new BizException("用户名已被注册，换一个试试");
        }

        User user = new User();
        user.setUsername(username);
        // 存进去的必须是密文，绝对不能是明文
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname().trim());
        user.setRole("USER");
        user.setCreateTime(LocalDateTime.now());

        try {
            userDao.insert(user);
        } catch (DuplicateKeyException e) {
            // 并发场景下被数据库唯一索引拦住了，把底层异常翻译成人话
            throw new BizException("用户名已被注册，换一个试试");
        }
    }

    @Override
    public User login(LoginDTO dto) {
        User user = userDao.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername().trim()));

        // 用户名不存在和密码错误，故意返回同一句提示。
        // 如果分开提示"用户不存在"/"密码错误"，等于告诉攻击者哪个用户名是真实存在的。
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        return user;
    }

}

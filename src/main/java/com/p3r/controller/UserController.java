package com.p3r.controller;

import com.p3r.common.R;
import com.p3r.common.SessionConst;
import com.p3r.dto.LoginDTO;
import com.p3r.dto.RegisterDTO;
import com.p3r.dto.UserVO;
import com.p3r.entity.User;
import com.p3r.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

/**
 * 用户接口：注册 / 登录 / 退出 / 查询当前登录用户
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public R register(@RequestBody @Valid RegisterDTO dto) {
        userService.register(dto);
        return R.ok("注册成功，请登录");
    }

    /**
     * 登录。
     * <p>
     * 校验通过后把用户存进 session，浏览器会自动拿到一个 JSESSIONID 的 Cookie，
     * 之后的请求带上它，服务端就能认出"这是谁"。
     */
    @PostMapping("/login")
    public R login(@RequestBody @Valid LoginDTO dto, HttpSession session) {
        User user = userService.login(dto);
        session.setAttribute(SessionConst.LOGIN_USER, user);
        return R.ok("登录成功").put("data", toVO(user));
    }

    /**
     * 退出登录。invalidate() 会把整个 session 作废。
     */
    @PostMapping("/logout")
    public R logout(HttpSession session) {
        session.invalidate();
        return R.ok("已退出登录");
    }

    /**
     * 查询当前登录用户。
     * <p>
     * 前端每次打开页面调一次：登录了就显示昵称，没登录就显示"登录"按钮。
     * 这个方法被拦截器保护，能走到这里说明 user 一定不为 null。
     */
    @GetMapping("/current")
    public R current(HttpSession session) {
        User user = (User) session.getAttribute(SessionConst.LOGIN_USER);
        return R.ok().put("data", toVO(user));
    }

    /**
     * 实体转 VO：不直接返回 User，避免把密码密文带出去。
     */
    private UserVO toVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRole(user.getRole());
        return vo;
    }

}

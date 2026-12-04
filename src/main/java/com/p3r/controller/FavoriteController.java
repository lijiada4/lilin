package com.p3r.controller;

import com.p3r.common.R;
import com.p3r.common.SessionConst;
import com.p3r.dto.FavoriteDTO;
import com.p3r.entity.User;
import com.p3r.service.FavoriteService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 收藏接口。整个 /api/favorite/** 都在登录拦截器保护范围内。
 */
@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    /** 单页最多取多少条 */
    private static final int MAX_PAGE_SIZE = 50;

    @Autowired
    private FavoriteService favoriteService;

    @PostMapping("/add")
    public R add(@RequestBody @Valid FavoriteDTO dto, HttpSession session) {
        favoriteService.add(dto, currentUserId(session));
        return R.ok("收藏成功");
    }

    @PostMapping("/remove")
    public R remove(@RequestBody @Valid FavoriteDTO dto, HttpSession session) {
        favoriteService.remove(dto, currentUserId(session));
        return R.ok("已取消收藏");
    }

    @GetMapping("/list")
    public R list(@RequestParam(defaultValue = "1") Integer page,
                  @RequestParam(defaultValue = "8") Integer size,
                  @RequestParam(required = false) String type,
                  @RequestParam(required = false) String keyword,
                  HttpSession session) {

        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1 || size > MAX_PAGE_SIZE) {
            size = 8;
        }

        return R.ok().put("data",
                favoriteService.pageList(page, size, type, keyword, currentUserId(session)));
    }

    /**
     * 当前用户收藏的某一类对象的ID，前端用来把图鉴卡片标成“已收藏”。
     */
    @GetMapping("/ids")
    public R ids(@RequestParam String type, HttpSession session) {
        return R.ok().put("data", favoriteService.targetIds(type, currentUserId(session)));
    }

    private Long currentUserId(HttpSession session) {
        User user = (User) session.getAttribute(SessionConst.LOGIN_USER);
        return user.getId();
    }

}

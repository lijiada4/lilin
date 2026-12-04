package com.p3r.controller;

import com.p3r.common.R;
import com.p3r.service.CharacterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 角色图鉴接口。游客也能浏览，所以不在登录拦截器的保护名单里。
 */
@RestController
@RequestMapping("/api/character")
public class CharacterController {

    /** 单页最多取多少条，防止有人传 ?size=999999 把整张表拖出来 */
    private static final int MAX_PAGE_SIZE = 50;

    @Autowired
    private CharacterService characterService;

    @GetMapping("/list")
    public R list(@RequestParam(defaultValue = "1") Integer page,
                  @RequestParam(defaultValue = "8") Integer size,
                  @RequestParam(required = false) String keyword) {

        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1 || size > MAX_PAGE_SIZE) {
            size = 8;
        }

        return R.ok().put("data", characterService.pageList(page, size, keyword));
    }

}

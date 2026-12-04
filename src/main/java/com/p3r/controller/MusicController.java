package com.p3r.controller;

import com.p3r.common.R;
import com.p3r.service.MusicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 歌曲查询接口（前台用）。
 * <p>
 * 这个接口不要求登录，游客也能看到播放列表。
 */
@RestController
@RequestMapping("/api/music")
public class MusicController {

    /** 单页最多取多少条 */
    private static final int MAX_PAGE_SIZE = 50;

    @Autowired
    private MusicService musicService;

    @GetMapping("/list")
    public R list(@RequestParam(defaultValue = "1") Integer page,
                  @RequestParam(defaultValue = "10") Integer size,
                  @RequestParam(required = false) String keyword) {

        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1 || size > MAX_PAGE_SIZE) {
            size = 10;
        }

        return R.ok().put("data", musicService.pageList(page, size, keyword));
    }

}

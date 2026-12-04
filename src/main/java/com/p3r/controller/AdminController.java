package com.p3r.controller;

import com.p3r.common.R;
import com.p3r.dto.CharacterSaveDTO;
import com.p3r.dto.MusicSaveDTO;
import com.p3r.service.CharacterService;
import com.p3r.service.MessageService;
import com.p3r.service.MusicService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台管理接口：角色的增删改查、歌曲的增删改查、留言的查询与删除。
 * <p>
 * 整个 /api/admin/** 由 AdminInterceptor 保护：没登录 401，非管理员 403。
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    /** 单页最多取多少条 */
    private static final int MAX_PAGE_SIZE = 50;
    /** 后台默认每页条数 */
    private static final int DEFAULT_PAGE_SIZE = 10;

    @Autowired
    private CharacterService characterService;

    @Autowired
    private MusicService musicService;

    @Autowired
    private MessageService messageService;

    // ------------------------------------------------------------
    // 角色管理
    // ------------------------------------------------------------

    @GetMapping("/character/list")
    public R characterList(@RequestParam(defaultValue = "1") Integer page,
                           @RequestParam(defaultValue = "10") Integer size,
                           @RequestParam(required = false) String keyword) {
        return R.ok().put("data",
                characterService.pageList(normalizePage(page), normalizeSize(size), keyword));
    }

    @PostMapping("/character")
    public R characterAdd(@RequestBody @Valid CharacterSaveDTO dto) {
        characterService.add(dto);
        return R.ok("新增成功");
    }

    @PutMapping("/character/{id}")
    public R characterUpdate(@PathVariable Long id, @RequestBody @Valid CharacterSaveDTO dto) {
        characterService.update(id, dto);
        return R.ok("修改成功");
    }

    @DeleteMapping("/character/{id}")
    public R characterDelete(@PathVariable Long id) {
        characterService.delete(id);
        return R.ok("删除成功");
    }

    // ------------------------------------------------------------
    // 歌曲管理
    // ------------------------------------------------------------

    @GetMapping("/music/list")
    public R musicList(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestParam(required = false) String keyword) {
        return R.ok().put("data",
                musicService.pageList(normalizePage(page), normalizeSize(size), keyword));
    }

    @PostMapping("/music")
    public R musicAdd(@RequestBody @Valid MusicSaveDTO dto) {
        musicService.add(dto);
        return R.ok("新增成功");
    }

    @PutMapping("/music/{id}")
    public R musicUpdate(@PathVariable Long id, @RequestBody @Valid MusicSaveDTO dto) {
        musicService.update(id, dto);
        return R.ok("修改成功");
    }

    @DeleteMapping("/music/{id}")
    public R musicDelete(@PathVariable Long id) {
        musicService.delete(id);
        return R.ok("删除成功");
    }

    // ------------------------------------------------------------
    // 留言管理
    // ------------------------------------------------------------

    @GetMapping("/message/list")
    public R messageList(@RequestParam(defaultValue = "1") Integer page,
                         @RequestParam(defaultValue = "10") Integer size,
                         @RequestParam(required = false) String keyword) {
        return R.ok().put("data",
                messageService.pageListForAdmin(normalizePage(page), normalizeSize(size), keyword));
    }

    @DeleteMapping("/message/{id}")
    public R messageDelete(@PathVariable Long id) {
        messageService.deleteByAdmin(id);
        return R.ok("删除成功");
    }

    // ------------------------------------------------------------
    // 分页参数归一化
    // ------------------------------------------------------------

    private int normalizePage(Integer page) {
        return page == null || page < 1 ? 1 : page;
    }

    private int normalizeSize(Integer size) {
        return size == null || size < 1 || size > MAX_PAGE_SIZE ? DEFAULT_PAGE_SIZE : size;
    }

}

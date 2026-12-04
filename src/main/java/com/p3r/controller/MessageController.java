package com.p3r.controller;

import com.p3r.common.R;
import com.p3r.common.SessionConst;
import com.p3r.dto.MessageAddDTO;
import com.p3r.entity.User;
import com.p3r.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

/**
 * 留言接口
 */
@RestController
@RequestMapping("/api/message")
public class MessageController {

    /** 单页最多取多少条。不设上限的话，有人传 ?size=999999 就能把整张表拖出来 */
    private static final int MAX_PAGE_SIZE = 50;

    @Autowired
    private MessageService messageService;

    /**
     * 留言列表（分页）。
     * <p>
     * 这个接口**不要求登录**，游客也能看，所以它在拦截器的排除名单里。
     * 因此这里取到的 current 可能是 null，要自己判空。
     */
    @GetMapping("/list")
    public R list(@RequestParam(defaultValue = "1") Integer page,
                  @RequestParam(defaultValue = "10") Integer size,
                  @RequestParam(required = false) String keyword,
                  HttpSession session) {

        // 分页参数是前端传来的，不能直接信。负数、0、超大值都往合理范围里掰。
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1 || size > MAX_PAGE_SIZE) {
            size = 10;
        }

        User current = (User) session.getAttribute(SessionConst.LOGIN_USER);
        Long currentUserId = current == null ? null : current.getId();

        return R.ok().put("data", messageService.pageList(page, size, keyword, currentUserId));
    }

    /**
     * 发表留言。此接口被拦截器保护，未登录会直接返回 401，走不到这里。
     */
    @PostMapping("/add")
    public R add(@RequestBody @Valid MessageAddDTO dto, HttpSession session) {
        User current = (User) session.getAttribute(SessionConst.LOGIN_USER);
        messageService.add(dto.getContent(), current);
        return R.ok("留言成功");
    }

    /**
     * 删除留言。能不能删由 Service 判断（作者本人才能删）。
     */
    @DeleteMapping("/{id}")
    public R delete(@PathVariable Long id, HttpSession session) {
        User current = (User) session.getAttribute(SessionConst.LOGIN_USER);
        messageService.delete(id, current);
        return R.ok("删除成功");
    }

}

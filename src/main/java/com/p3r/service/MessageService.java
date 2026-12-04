package com.p3r.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.p3r.dto.MessageVO;
import com.p3r.entity.Message;
import com.p3r.entity.User;

/**
 * 留言业务接口
 */
public interface MessageService {

    /**
     * 分页查询留言，按时间倒序（最新的在前）
     *
     * @param keyword       按昵称 / 内容模糊搜索；为空则查全部
     * @param currentUserId 当前登录用户ID；游客传 null
     *                      —— 用来给每条留言标记 mine 字段，前端据此决定显示不显示删除按钮
     */
    Page<MessageVO> pageList(int page, int size, String keyword, Long currentUserId);

    /**
     * 发表留言
     *
     * @param content 已经过校验，但这里还会再 trim 一次并复查长度
     * @param author  当前登录用户
     * @throws com.p3r.common.BizException 内容为空或超长时
     */
    void add(String content, User author);

    /**
     * 删除留言
     *
     * @throws com.p3r.common.BizException 留言不存在、或不是自己的留言时
     */
    void delete(Long id, User currentUser);

    /**
     * 后台分页查询留言，支持按昵称 / 内容模糊搜索
     */
    Page<Message> pageListForAdmin(int page, int size, String keyword);

    /**
     * 后台删除任意留言（不校验作者）
     *
     * @throws com.p3r.common.BizException 留言不存在时
     */
    void deleteByAdmin(Long id);

}

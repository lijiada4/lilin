package com.p3r.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.p3r.common.BizException;
import com.p3r.dao.MessageDao;
import com.p3r.dto.MessageVO;
import com.p3r.entity.Message;
import com.p3r.entity.User;
import com.p3r.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 留言业务实现
 */
@Service
public class MessageServiceImpl implements MessageService {

    /** 留言长度上限。DTO 上的 @Size 也写的是 100，这里再兜一道 */
    private static final int MAX_CONTENT_LENGTH = 100;

    @Autowired
    private MessageDao messageDao;

    @Override
    public Page<MessageVO> pageList(int page, int size, String keyword, Long currentUserId) {
        Page<Message> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(Message::getNickname, kw)
                    .or().like(Message::getContent, kw));
        }
        // 按时间倒序。加 id 作为第二排序键：create_time 精度只到秒，
        // 同一秒内发的两条留言时间完全一样，只按时间排的话翻页时可能重复或漏掉。
        wrapper.orderByDesc(Message::getCreateTime).orderByDesc(Message::getId);

        messageDao.selectPage(pageParam, wrapper);

        // 把查出来的实体转成 VO，顺便标记哪些是当前用户自己发的
        List<MessageVO> voList = new ArrayList<>(pageParam.getRecords().size());
        for (Message m : pageParam.getRecords()) {
            MessageVO vo = new MessageVO();
            vo.setId(m.getId());
            vo.setNickname(m.getNickname());
            vo.setContent(m.getContent());
            vo.setCreateTime(m.getCreateTime());
            // 游客（currentUserId 为 null）眼里所有留言都不是自己的
            vo.setMine(currentUserId != null && currentUserId.equals(m.getUserId()));
            voList.add(vo);
        }

        Page<MessageVO> result = new Page<>(pageParam.getCurrent(), pageParam.getSize(), pageParam.getTotal());
        result.setRecords(voList);
        return result;
    }

    @Override
    public void add(String content, User author) {
        // trim 两件事：去掉首尾空格再存；复查 trim 之后的长度
        String trimmed = content == null ? "" : content.trim();
        if (trimmed.isEmpty()) {
            throw new BizException("留言内容不能为空");
        }
        if (trimmed.length() > MAX_CONTENT_LENGTH) {
            throw new BizException("留言最多 " + MAX_CONTENT_LENGTH + " 字");
        }

        Message message = new Message();
        message.setUserId(author.getId());
        // 昵称冗余存一份：列表展示不用关联查 user 表。
        // 代价是用户以后改昵称，老留言显示的还是旧昵称——对这个场景可以接受。
        message.setNickname(author.getNickname());
        message.setContent(trimmed);
        message.setCreateTime(LocalDateTime.now());

        messageDao.insert(message);
    }

    @Override
    public void delete(Long id, User currentUser) {
        Message message = messageDao.selectById(id);
        if (message == null) {
            throw new BizException("留言不存在，可能已经被删掉了");
        }

        // 这一步是**必须的**。前端只是不显示别人的删除按钮，
        // 但任何人都能直接构造请求调用这个接口删掉别人的留言——这类漏洞叫"越权访问"。
        if (!message.getUserId().equals(currentUser.getId())) {
            throw new BizException("只能删除自己的留言");
        }

        messageDao.deleteById(id);
    }

    @Override
    public Page<Message> pageListForAdmin(int page, int size, String keyword) {
        Page<Message> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            // 昵称或内容命中都算，外层用 and 包住这组 or
            wrapper.and(w -> w.like(Message::getNickname, kw)
                    .or().like(Message::getContent, kw));
        }
        wrapper.orderByDesc(Message::getCreateTime).orderByDesc(Message::getId);

        messageDao.selectPage(pageParam, wrapper);
        return pageParam;
    }

    @Override
    public void deleteByAdmin(Long id) {
        if (messageDao.selectById(id) == null) {
            throw new BizException("留言不存在，可能已经被删掉了");
        }
        messageDao.deleteById(id);
    }

}

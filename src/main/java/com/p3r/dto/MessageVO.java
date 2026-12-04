package com.p3r.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 返回给前端的一条留言
 */
@Data
public class MessageVO {

    private Long id;

    private String nickname;

    private String content;

    /** 留言时间，序列化成 "2026-10-18T16:30:00" 格式给前端 */
    private LocalDateTime createTime;

    /**
     * 这条留言是不是当前登录用户自己发的。
     * <p>
     * 前端靠这个字段决定要不要显示"删除"按钮。
     * 但**这只是体验优化，不是安全措施**——删除接口里还会再校验一次作者身份。
     */
    private Boolean mine;

}

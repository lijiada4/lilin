package com.p3r.common;

/**
 * 业务异常。
 * <p>
 * 用来表达"这个操作在业务上不允许"，比如：
 * 用户名已存在、密码错误、只能删除自己的留言……
 * <p>
 * 和普通异常的区别：业务异常是**预料之中**的，错误信息可以直接展示给用户看，
 * 所以 GlobalExceptionHandler 会原样把 message 返回给前端；
 * 而其它未预料的异常（空指针、数据库连不上）只会返回一句笼统的提示。
 */
public class BizException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int code;

    public BizException(String message) {
        this(R.CODE_FAIL, message);
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }

}

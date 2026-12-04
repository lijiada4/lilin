package com.p3r.common;

import java.util.HashMap;

/**
 * 统一返回结果。
 * <p>
 * 沿用谷粒商城的写法：直接继承 HashMap，这样想往返回体里塞什么字段都行，
 * 不用为每种接口单独定一个 Response 类。
 * <p>
 * 返回的 JSON 长这样：{"code":0, "msg":"success", "data":{...}}
 */
public class R extends HashMap<String, Object> {

    private static final long serialVersionUID = 1L;

    /** 成功 */
    public static final int CODE_SUCCESS = 0;
    /** 业务失败（参数不合法、用户名已存在、越权删除等） */
    public static final int CODE_FAIL = 1;
    /** 未登录 / 登录已过期。前端看到这个码就弹登录框 */
    public static final int CODE_UNAUTHORIZED = 401;

    public R() {
        put("code", CODE_SUCCESS);
        put("msg", "success");
    }

    public static R ok() {
        return new R();
    }

    public static R ok(String msg) {
        R r = new R();
        r.put("msg", msg);
        return r;
    }

    public static R error(String msg) {
        return error(CODE_FAIL, msg);
    }

    public static R error(int code, String msg) {
        R r = new R();
        r.put("code", code);
        r.put("msg", msg);
        return r;
    }

    /**
     * 重写 put 让它返回 R 本身，这样才能链式调用：R.ok().put("data", xxx)
     */
    @Override
    public R put(String key, Object value) {
        super.put(key, value);
        return this;
    }

}

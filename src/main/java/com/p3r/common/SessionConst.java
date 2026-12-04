package com.p3r.common;

/**
 * session 属性名的常量。
 * <p>
 * 登录用户存在 session 里，key 就这一个字符串。
 * 集中放一处是为了防止各处手写字符串写错——比如 Controller 里存 "loginUser"、
 * 拦截器里取 "LoginUser"，编译期不报错，运行时就是死活拿不到，很难查。
 */
public class SessionConst {

    /** session 中保存当前登录用户的 key */
    public static final String LOGIN_USER = "loginUser";

    private SessionConst() {
    }

}

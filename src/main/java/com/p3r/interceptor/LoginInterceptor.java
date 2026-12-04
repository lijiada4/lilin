package com.p3r.interceptor;

import com.p3r.common.SessionConst;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * 登录校验拦截器。
 * <p>
 * 作用：把"必须登录"这件事从每个 Controller 方法里抽出来，统一在一处判断。
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    /**
     * 在 Controller 方法执行**之前**调用。
     *
     * @return true 放行；false 拦截，后续的 Controller 不会执行
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        HttpSession session = request.getSession();
        if (session.getAttribute(SessionConst.LOGIN_USER) != null) {
            return true;
        }

        // 未登录。这里直接写回一段 JSON，而不是 sendRedirect 到登录页——
        // 因为前端是用 fetch 调的，收到重定向后拿到的是一整页 HTML，
        // res.json() 会抛 "Unexpected token <" 之类的解析错误，
        // 排查半天才会发现真正原因是没登录。
        // HTTP 状态码设成 401，前端据此就能识别"该弹登录框了"。
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"msg\":\"请先登录\"}");
        return false;
    }

}

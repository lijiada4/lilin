package com.p3r.interceptor;

import com.p3r.common.SessionConst;
import com.p3r.entity.User;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * 管理员校验拦截器。
 * <p>
 * 挂在 /api/admin/** 上：没登录返回 401，登录了但不是 ADMIN 返回 403。
 * 前端据此分别提示"请先登录"和"没有管理员权限"。
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute(SessionConst.LOGIN_USER);

        if (user == null) {
            writeJson(response, HttpServletResponse.SC_UNAUTHORIZED, "请先登录");
            return false;
        }

        if (!"ADMIN".equals(user.getRole())) {
            writeJson(response, HttpServletResponse.SC_FORBIDDEN, "没有管理员权限");
            return false;
        }

        return true;
    }

    private void writeJson(HttpServletResponse response, int status, String msg) throws Exception {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + status + ",\"msg\":\"" + msg + "\"}");
    }

}

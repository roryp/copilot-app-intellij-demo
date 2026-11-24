package com.contoso.inventory.web;

import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Adds an X-Response-Time header to every API call. */
public class TimingInterceptor extends HandlerInterceptorAdapter {

    private static final String START = TimingInterceptor.class.getName() + ".start";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        long start = System.currentTimeMillis();
        request.setAttribute(START, start);
        response.setHeader("X-Response-Time", "0ms");
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                           org.springframework.web.servlet.ModelAndView modelAndView) {
        Object start = request.getAttribute(START);
        if (start instanceof Long) {
            response.setHeader("X-Response-Time", (System.currentTimeMillis() - (Long) start) + "ms");
        }
    }
}

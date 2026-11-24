package com.contoso.inventory.web;

import org.springframework.stereotype.Component;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

/** Echoes the caller's X-Request-Id, or makes one up, so store logs can be matched to calls. */
@Component
public class RequestIdFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        String id = ((HttpServletRequest) req).getHeader("X-Request-Id");
        if (id == null || id.isEmpty()) {
            id = UUID.randomUUID().toString();
        }
        ((HttpServletResponse) res).setHeader("X-Request-Id", id);
        chain.doFilter(req, res);
    }
}

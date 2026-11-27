package com.fooddonation.filter;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * Logging Filter - logs all incoming requests.
 */
public class LoggingFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        System.out.println("[LoggingFilter] Initialized");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;

        long startTime = System.currentTimeMillis();
        String method = httpRequest.getMethod();
        String uri = httpRequest.getRequestURI();
        String remoteAddr = httpRequest.getRemoteAddr();

        // Log the request
        System.out.println("[LOG] " + method + " " + uri + " from " + remoteAddr);

        // Continue filter chain
        chain.doFilter(request, response);

        // Log response time
        long duration = System.currentTimeMillis() - startTime;
        System.out.println("[LOG] " + method + " " + uri + " completed in " + duration + "ms");
    }

    @Override
    public void destroy() {
        System.out.println("[LoggingFilter] Destroyed");
    }
}

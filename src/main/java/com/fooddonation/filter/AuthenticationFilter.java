package com.fooddonation.filter;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Authentication Filter - restricts access to protected URLs.
 */
public class AuthenticationFilter implements Filter {

    /**
     * Filter init.
     */
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        System.out.println("[AuthFilter] Initialized");
    }

    /**
     * Filter incoming requests.
     */
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        // Check if user is logged in
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            // Not authenticated - redirect to login
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Check role-based access
        String role = (String) session.getAttribute("role");
        String uri = request.getRequestURI();

        if (uri.contains("/admin/") && !"ADMIN".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (uri.contains("/donor/") && !"DONOR".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (uri.contains("/recipient/") && !"RECIPIENT".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // User is authenticated - continue the filter chain
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        System.out.println("[AuthFilter] Destroyed");
    }
}

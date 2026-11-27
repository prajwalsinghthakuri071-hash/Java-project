package com.fooddonation.servlet;

import com.fooddonation.exception.AuthenticationException;
import com.fooddonation.exception.FoodDonationException;
import com.fooddonation.model.User;
import com.fooddonation.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * Login Servlet - handles user authentication.
 */
@SuppressWarnings("serial")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private transient UserService userService;

    /**
     * Servlet lifecycle - init method.
     */
    @Override
    public void init() throws ServletException {
        super.init();
        userService = new UserService();
        System.out.println("[LoginServlet] Initialized");
    }

    /**
     * Handle GET request - display login form.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Check if already logged in
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            response.sendRedirect(request.getContextPath() + user.getDashboardPath());
            return;
        }

        // Check for "remember me" cookie
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("rememberedUser".equals(cookie.getName())) {
                    request.setAttribute("rememberedUser", cookie.getValue());
                    break;
                }
            }
        }

        request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
    }

    /**
     * Handle POST request - process login.
     *               request parameters, response redirect
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String rememberMe = request.getParameter("rememberMe");

        try {
            // Authenticate user
            User user = userService.login(username, password);

            // Create session
            HttpSession session = request.getSession(true);
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole().name());
            session.setMaxInactiveInterval(30 * 60); // 30 minutes

            // Set "remember me" cookie
            if ("on".equals(rememberMe)) {
                Cookie userCookie = new Cookie("rememberedUser", username);
                userCookie.setMaxAge(7 * 24 * 60 * 60); // 7 days
                userCookie.setPath("/");
                response.addCookie(userCookie);
            }

            // Redirect to appropriate dashboard
            response.sendRedirect(request.getContextPath() + user.getDashboardPath());

        } catch (AuthenticationException e) {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
        } catch (FoodDonationException e) {
            request.setAttribute("error", "Login failed: " + e.getMessage());
            request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
        }
    }

    /**
     * Servlet lifecycle - destroy method.
     */
    @Override
    public void destroy() {
        System.out.println("[LoginServlet] Destroyed");
        super.destroy();
    }
}

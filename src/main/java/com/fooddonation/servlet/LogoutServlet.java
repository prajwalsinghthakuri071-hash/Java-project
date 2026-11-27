package com.fooddonation.servlet;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * Logout Servlet - handles session invalidation.
 */
@SuppressWarnings("serial")
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Invalidate session
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        // Clear remember-me cookie
        Cookie userCookie = new Cookie("rememberedUser", "");
        userCookie.setMaxAge(0); // Delete cookie
        userCookie.setPath("/");
        response.addCookie(userCookie);

        // Redirect to login with URL parameter
        response.sendRedirect(request.getContextPath() + "/login?logout=true");
    }
}

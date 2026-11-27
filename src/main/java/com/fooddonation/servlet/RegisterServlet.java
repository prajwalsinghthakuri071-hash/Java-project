package com.fooddonation.servlet;

import com.fooddonation.exception.DuplicateUserException;
import com.fooddonation.exception.FoodDonationException;
import com.fooddonation.model.User;
import com.fooddonation.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * Register Servlet - handles user registration.
 */
@SuppressWarnings("serial")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private transient UserService userService;

    @Override
    public void init() throws ServletException {
        userService = new UserService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/jsp/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String fullName = request.getParameter("fullName");
        String address = request.getParameter("address");
        String role = request.getParameter("role");
        String organizationName = request.getParameter("organizationName");

        try {
            User user = userService.registerUser(username, password, email, phone,
                    fullName, address, role, organizationName);

            // Set success message and redirect to login
            request.getSession().setAttribute("successMessage",
                    "Registration successful! Welcome, " + user.getFullName() + ". Please login.");
            response.sendRedirect(request.getContextPath() + "/login");

        } catch (DuplicateUserException e) {
            request.setAttribute("error", "Username already exists. Please choose another.");
            request.getRequestDispatcher("/jsp/register.jsp").forward(request, response);
        } catch (FoodDonationException e) {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/jsp/register.jsp").forward(request, response);
        }
    }
}

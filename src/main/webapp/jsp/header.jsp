<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.fooddonation.model.User" %>
<%--
  Header component included across all JSP pages.
--%>
<%
    // Implicit object: session
    User loggedInUser = (User) session.getAttribute("user");
    String appTitle = (String) application.getAttribute("appName");
    if (appTitle == null) appTitle = "Food Donation Platform";
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= appTitle %></title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
<header>
    <div class="navbar">
        <a href="<%= request.getContextPath() %>/" class="nav-brand">
            🍲 <%= appTitle %>
        </a>
        <ul class="nav-links">
            <li><a href="<%= request.getContextPath() %>/">Home</a></li>
            <% if (loggedInUser == null) { %>
                <li><a href="<%= request.getContextPath() %>/login">Login</a></li>
                <li><a href="<%= request.getContextPath() %>/register" class="btn btn-primary btn-sm">Register</a></li>
            <% } else { %>
                <%-- Role-specific navigation links --%>
                <li><a href="<%= request.getContextPath() %><%= loggedInUser.getDashboardPath() %>">Dashboard</a></li>
                <% if ("DONOR".equals(loggedInUser.getRole().name())) { %>
                    <li><a href="<%= request.getContextPath() %>/donor/add-donation">+ Donate Food</a></li>
                <% } else if ("ADMIN".equals(loggedInUser.getRole().name())) { %>
                    <li><a href="<%= request.getContextPath() %>/admin/reports">Reports</a></li>
                <% } %>
                <li class="nav-user">
                    <span><%= loggedInUser.getFullName() %></span>
                    <span class="badge-role"><%= loggedInUser.getRole().name() %></span>
                    <a href="<%= request.getContextPath() %>/logout" class="btn btn-danger btn-sm">Logout</a>
                </li>
            <% } %>
        </ul>
    </div>
</header>
<main class="container">

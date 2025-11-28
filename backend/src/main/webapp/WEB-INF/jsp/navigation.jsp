<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.moviebooking.model.User" %>
<%
    User currentUser = (User) session.getAttribute("user");
    String contextPath = request.getContextPath();
%>
<nav class="navbar">
    <div class="container">
        <div class="nav-brand">
            <a href="<%=contextPath%>/home">Movie Booking System</a>
        </div>
        <ul class="nav-menu">
            <li><a href="<%=contextPath%>/home">Home</a></li>
            <% if (currentUser != null) { %>
                <li><a href="<%=contextPath%>/bookings">My Bookings</a></li>
                <% if ("admin".equals(currentUser.getRole())) { %>
                    <li><a href="<%=contextPath%>/admin">Admin Dashboard</a></li>
                <% } %>
                <li>
                    <span class="user-info">Welcome, <%=currentUser.getName()%></span>
                </li>
                <li>
                    <form action="<%=contextPath%>/logout" method="post" style="display:inline;">
                        <button type="submit" class="btn btn-link">Logout</button>
                    </form>
                </li>
            <% } else { %>
                <li><a href="<%=contextPath%>/login">Login</a></li>
                <li><a href="<%=contextPath%>/signup">Sign Up</a></li>
            <% } %>
        </ul>
    </div>
</nav>

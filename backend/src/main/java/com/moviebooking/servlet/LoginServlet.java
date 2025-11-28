package com.moviebooking.servlet;

import com.moviebooking.dao.UserDAO;
import com.moviebooking.model.User;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Forward to login JSP page
        request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        
        // Check if this is an API request from Angular
        boolean isApiRequest = "XMLHttpRequest".equals(request.getHeader("X-Requested-With")) ||
                              request.getHeader("Origin") != null;

        if (email == null || password == null || email.trim().isEmpty() || password.trim().isEmpty()) {
            if (isApiRequest) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.setContentType("application/json");
                response.getWriter().write("{\"success\":false,\"message\":\"Email and password are required\"}");
            } else {
                request.setAttribute("error", "Email and password are required");
                request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
            }
            return;
        }

        try {
            // Find user by email and password
            User user = userDAO.findByEmailAndPassword(email, password);
            
            if (user != null) {
                // Create session
                HttpSession session = request.getSession();
                session.setAttribute("user", user);
                session.setMaxInactiveInterval(30 * 60); // 30 minutes
                
                if (isApiRequest) {
                    // Return JSON response for API requests
                    response.setContentType("application/json");
                    response.setCharacterEncoding("UTF-8");
                    // Don't send password in response
                    user.setPassword(null);
                    response.getWriter().write(gson.toJson(user));
                } else {
                    // Redirect for browser requests
                    if ("admin".equals(user.getRole())) {
                        response.sendRedirect(request.getContextPath() + "/admin");
                    } else {
                        response.sendRedirect(request.getContextPath() + "/home");
                    }
                }
            } else {
                if (isApiRequest) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"success\":false,\"message\":\"Invalid email or password\"}");
                } else {
                    request.setAttribute("error", "Invalid email or password");
                    request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (isApiRequest) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.setContentType("application/json");
                response.getWriter().write("{\"success\":false,\"message\":\"An error occurred during login\"}");
            } else {
                request.setAttribute("error", "An error occurred during login");
                request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
            }
        }
    }
}

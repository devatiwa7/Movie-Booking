package com.moviebooking.servlet;

import com.google.gson.Gson;
import com.moviebooking.dao.UserDAO;
import com.moviebooking.model.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

/**
 * User Servlet - Handles authentication and user management
 * Endpoints:
 * GET /api/users - Get all users
 * GET /api/users?email=x&password=y - Login
 * POST /api/users - Register new user
 * PUT /api/users/{id} - Update user
 * DELETE /api/users/{id} - Delete user
 */
@WebServlet("/api/users/*")
public class UserServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String pathInfo = request.getPathInfo();
            String email = request.getParameter("email");
            String password = request.getParameter("password");

            // Login request
            if (email != null && password != null) {
                User user = userDAO.findByEmailAndPassword(email, password);
                if (user != null) {
                    // Remove password from response for security
                    user.setPassword(null);
                    out.print(gson.toJson(new User[] { user }));
                    response.setStatus(HttpServletResponse.SC_OK);
                } else {
                    out.print(gson.toJson(new User[] {}));
                    response.setStatus(HttpServletResponse.SC_OK);
                }
            }
            // Get single user by ID
            else if (pathInfo != null && pathInfo.length() > 1) {
                Long userId = Long.parseLong(pathInfo.substring(1));
                User user = userDAO.findById(userId);
                if (user != null) {
                    user.setPassword(null);
                    out.print(gson.toJson(user));
                    response.setStatus(HttpServletResponse.SC_OK);
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print("{\"error\": \"User not found\"}");
                }
            }
            // Get all users
            else {
                List<User> users = userDAO.findAll();
                // Remove passwords for security
                users.forEach(u -> u.setPassword(null));
                out.print(gson.toJson(users));
                response.setStatus(HttpServletResponse.SC_OK);
            }
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\": \"" + e.getMessage() + "\"}");
            e.printStackTrace();
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"Invalid user ID\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            // Read request body
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            // Parse JSON to User object
            User user = gson.fromJson(sb.toString(), User.class);

            // Check if user already exists
            User existingUser = userDAO.findByEmail(user.getEmail());
            if (existingUser != null) {
                response.setStatus(HttpServletResponse.SC_CONFLICT);
                out.print("{\"error\": \"User already exists\"}");
                return;
            }

            // Set default role if not specified
            if (user.getRole() == null || user.getRole().isEmpty()) {
                user.setRole("user");
            }

            // Create user
            Long userId = userDAO.create(user);
            user.setId(userId);
            user.setPassword(null); // Remove password from response

            out.print(gson.toJson(user));
            response.setStatus(HttpServletResponse.SC_CREATED);
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\": \"" + e.getMessage() + "\"}");
            e.printStackTrace();
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"Invalid request body\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.length() <= 1) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"error\": \"User ID required\"}");
                return;
            }

            Long userId = Long.parseLong(pathInfo.substring(1));

            // Read request body
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            User user = gson.fromJson(sb.toString(), User.class);
            user.setId(userId);

            int updated = userDAO.update(user);
            if (updated > 0) {
                user.setPassword(null);
                out.print(gson.toJson(user));
                response.setStatus(HttpServletResponse.SC_OK);
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"error\": \"User not found\"}");
            }
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\": \"" + e.getMessage() + "\"}");
            e.printStackTrace();
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"Invalid user ID\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.length() <= 1) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"error\": \"User ID required\"}");
                return;
            }

            Long userId = Long.parseLong(pathInfo.substring(1));
            int deleted = userDAO.delete(userId);

            if (deleted > 0) {
                response.setStatus(HttpServletResponse.SC_NO_CONTENT);
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"error\": \"User not found\"}");
            }
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\": \"" + e.getMessage() + "\"}");
            e.printStackTrace();
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"Invalid user ID\"}");
        }
    }
}

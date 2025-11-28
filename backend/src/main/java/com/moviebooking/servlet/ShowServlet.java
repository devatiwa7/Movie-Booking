package com.moviebooking.servlet;

import com.google.gson.Gson;
import com.moviebooking.dao.ShowDAO;
import com.moviebooking.model.Show;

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

@WebServlet("/api/shows/*")
public class ShowServlet extends HttpServlet {
    private ShowDAO showDAO = new ShowDAO();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String pathInfo = request.getPathInfo();
            String movieId = request.getParameter("movieId");
            String theaterId = request.getParameter("theaterId");

            if (movieId != null && theaterId != null) {
                List<Show> shows = showDAO.findByMovieAndTheater(Long.parseLong(movieId), Long.parseLong(theaterId));
                out.print(gson.toJson(shows));
            } else if (movieId != null) {
                List<Show> shows = showDAO.findByMovieId(Long.parseLong(movieId));
                out.print(gson.toJson(shows));
            } else if (theaterId != null) {
                List<Show> shows = showDAO.findByTheaterId(Long.parseLong(theaterId));
                out.print(gson.toJson(shows));
            } else if (pathInfo != null && pathInfo.length() > 1) {
                Long showId = Long.parseLong(pathInfo.substring(1));
                Show show = showDAO.findById(showId);
                if (show != null) {
                    out.print(gson.toJson(show));
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print("{\"error\": \"Show not found\"}");
                }
            } else {
                List<Show> shows = showDAO.findAll();
                out.print(gson.toJson(shows));
            }
            response.setStatus(HttpServletResponse.SC_OK);
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\": \"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            Show show = gson.fromJson(sb.toString(), Show.class);
            Long showId = showDAO.create(show);
            show.setId(showId);
            
            out.print(gson.toJson(show));
            response.setStatus(HttpServletResponse.SC_CREATED);
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\": \"" + e.getMessage() + "\"}");
            e.printStackTrace();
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
                out.print("{\"error\": \"Show ID required\"}");
                return;
            }

            Long showId = Long.parseLong(pathInfo.substring(1));

            StringBuilder sb = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            Show show = gson.fromJson(sb.toString(), Show.class);
            show.setId(showId);

            int updated = showDAO.update(show);
            if (updated > 0) {
                out.print(gson.toJson(show));
                response.setStatus(HttpServletResponse.SC_OK);
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"error\": \"Show not found\"}");
            }
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\": \"" + e.getMessage() + "\"}");
            e.printStackTrace();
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
                out.print("{\"error\": \"Show ID required\"}");
                return;
            }

            Long showId = Long.parseLong(pathInfo.substring(1));
            int deleted = showDAO.delete(showId);
            
            if (deleted > 0) {
                response.setStatus(HttpServletResponse.SC_NO_CONTENT);
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"error\": \"Show not found\"}");
            }
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\": \"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }
}

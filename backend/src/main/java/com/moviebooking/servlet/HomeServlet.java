package com.moviebooking.servlet;

import com.moviebooking.dao.MovieDAO;
import com.moviebooking.model.Movie;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    private MovieDAO movieDAO = new MovieDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String searchQuery = request.getParameter("search");
        
        try {
            List<Movie> movies;
            if (searchQuery != null && !searchQuery.trim().isEmpty()) {
                movies = movieDAO.searchMovies(searchQuery.trim());
            } else {
                movies = movieDAO.findAll();
            }
            
            request.setAttribute("movies", movies);
            request.getRequestDispatcher("/WEB-INF/jsp/home.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error loading movies");
        }
    }
}

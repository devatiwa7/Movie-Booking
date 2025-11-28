package com.moviebooking.servlet;

import com.moviebooking.dao.MovieDAO;
import com.moviebooking.dao.ShowDAO;
import com.moviebooking.dao.TheaterDAO;
import com.moviebooking.model.Movie;
import com.moviebooking.model.Show;
import com.moviebooking.model.Theater;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

@WebServlet("/movie-details")
public class MovieDetailsServlet extends HttpServlet {
    private MovieDAO movieDAO = new MovieDAO();
    private ShowDAO showDAO = new ShowDAO();
    private TheaterDAO theaterDAO = new TheaterDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String movieIdStr = request.getParameter("id");
        
        if (movieIdStr == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Movie ID is required");
            return;
        }
        
        try {
            long movieId = Long.parseLong(movieIdStr);
            Movie movie = movieDAO.findById(movieId);
            
            if (movie == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Movie not found");
                return;
            }
            
            // Get shows for this movie
            List<Show> shows = showDAO.findByMovieId((long)movieId);
            
            // Group shows by theater
            Map<Theater, List<Show>> theaterShows = new LinkedHashMap<>();
            for (Show show : shows) {
                Theater theater = theaterDAO.findById(show.getTheaterId());
                if (theater != null) {
                    theaterShows.computeIfAbsent(theater, k -> new ArrayList<>()).add(show);
                }
            }
            
            request.setAttribute("movie", movie);
            request.setAttribute("theaterShows", theaterShows);
            request.getRequestDispatcher("/WEB-INF/jsp/movie-details.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid movie ID");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error loading movie details");
        }
    }
}

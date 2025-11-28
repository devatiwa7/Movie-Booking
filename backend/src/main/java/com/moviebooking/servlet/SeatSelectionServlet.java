package com.moviebooking.servlet;

import com.moviebooking.dao.BookingDAO;
import com.moviebooking.dao.MovieDAO;
import com.moviebooking.dao.ShowDAO;
import com.moviebooking.dao.TheaterDAO;
import com.moviebooking.model.Booking;
import com.moviebooking.model.Movie;
import com.moviebooking.model.Show;
import com.moviebooking.model.Theater;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/seat-selection")
public class SeatSelectionServlet extends HttpServlet {
    private ShowDAO showDAO = new ShowDAO();
    private MovieDAO movieDAO = new MovieDAO();
    private TheaterDAO theaterDAO = new TheaterDAO();
    private BookingDAO bookingDAO = new BookingDAO();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String showIdStr = request.getParameter("showId");
        
        if (showIdStr == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Show ID is required");
            return;
        }
        
        try {
            long showId = Long.parseLong(showIdStr);
            Show show = showDAO.findById(showId);
            
            if (show == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Show not found");
                return;
            }
            
            Movie movie = movieDAO.findById(show.getMovieId());
            Theater theater = theaterDAO.findById(show.getTheaterId());
            
            // Get booked seats for this show
            List<Booking> bookings = bookingDAO.findByShowId((long)showId);
            List<String> bookedSeats = new ArrayList<>();
            
            for (Booking booking : bookings) {
                try {
                    List<String> seats = gson.fromJson(booking.getSeats(), 
                        new TypeToken<List<String>>(){}.getType());
                    if (seats != null) {
                        bookedSeats.addAll(seats);
                    }
                } catch (Exception e) {
                    // Skip invalid seat data
                }
            }
            
            request.setAttribute("show", show);
            request.setAttribute("movie", movie);
            request.setAttribute("theater", theater);
            request.setAttribute("bookedSeats", bookedSeats);
            request.getRequestDispatcher("/WEB-INF/jsp/seat-selection.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid show ID");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error loading seat selection");
        }
    }
}

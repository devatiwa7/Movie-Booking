package com.moviebooking.servlet;

import com.moviebooking.dao.BookingDAO;
import com.moviebooking.dao.MovieDAO;
import com.moviebooking.dao.ShowDAO;
import com.moviebooking.dao.TheaterDAO;
import com.moviebooking.model.Booking;
import com.moviebooking.model.Movie;
import com.moviebooking.model.Show;
import com.moviebooking.model.Theater;
import com.moviebooking.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    private MovieDAO movieDAO = new MovieDAO();
    private TheaterDAO theaterDAO = new TheaterDAO();
    private ShowDAO showDAO = new ShowDAO();
    private BookingDAO bookingDAO = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (User) (session != null ? session.getAttribute("user") : null);
        
        if (user == null || !"admin".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }
        
        try {
            List<Movie> movies = movieDAO.findAll();
            List<Theater> theaters = theaterDAO.findAll();
            List<Show> shows = showDAO.findAll();
            List<Booking> bookings = bookingDAO.findAll();
            
            request.setAttribute("movies", movies);
            request.setAttribute("theaters", theaters);
            request.setAttribute("shows", shows);
            request.setAttribute("bookings", bookings);
            
            request.getRequestDispatcher("/WEB-INF/jsp/admin-dashboard.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error loading admin dashboard");
        }
    }
}

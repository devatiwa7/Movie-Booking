package com.moviebooking.servlet;

import com.moviebooking.dao.BookingDAO;
import com.moviebooking.dao.MovieDAO;
import com.moviebooking.dao.ShowDAO;
import com.moviebooking.dao.TheaterDAO;
import com.moviebooking.model.Booking;
import com.moviebooking.model.Show;
import com.moviebooking.model.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

@WebServlet("/bookings")
public class BookingsPageServlet extends HttpServlet {
    private BookingDAO bookingDAO = new BookingDAO();
    private ShowDAO showDAO = new ShowDAO();
    private MovieDAO movieDAO = new MovieDAO();
    private TheaterDAO theaterDAO = new TheaterDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (User) (session != null ? session.getAttribute("user") : null);

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            List<Booking> bookings = bookingDAO.findByUserId(user.getId());
            List<Map<String, Object>> bookingDetails = new ArrayList<>();

            for (Booking booking : bookings) {
                Map<String, Object> detail = new HashMap<>();
                detail.put("booking", booking);
                detail.put("show", showDAO.findById(booking.getShowId()));

                Show show = showDAO.findById(booking.getShowId());
                if (show != null) {
                    detail.put("movie", movieDAO.findById(show.getMovieId()));
                    detail.put("theater", theaterDAO.findById(show.getTheaterId()));
                }

                bookingDetails.add(detail);
            }

            request.setAttribute("bookingDetails", bookingDetails);
            request.getRequestDispatcher("/WEB-INF/jsp/bookings.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error loading bookings");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (User) (session != null ? session.getAttribute("user") : null);

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String showIdStr = request.getParameter("showId");
        String userIdStr = request.getParameter("userId");
        String seats = request.getParameter("seats");
        String totalPriceStr = request.getParameter("totalPrice");

        try {
            long showId = Long.parseLong(showIdStr);
            long userId = Long.parseLong(userIdStr);
            double totalPrice = Double.parseDouble(totalPriceStr);

            // Create booking
            Booking booking = new Booking();
            booking.setUserId(userId);
            booking.setShowId(showId);
            booking.setSeats(seats);
            booking.setTotalPrice(totalPrice);
            booking.setStatus("confirmed");
            booking.setPaymentStatus("pending");

            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy");
            booking.setBookingDate(new java.sql.Timestamp(sdf.parse(sdf.format(new Date())).getTime()));

            bookingDAO.create(booking);

            // Redirect to payment page
            response.sendRedirect(request.getContextPath() + "/payment?bookingId=" + booking.getId());
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error creating booking");
        }
    }
}

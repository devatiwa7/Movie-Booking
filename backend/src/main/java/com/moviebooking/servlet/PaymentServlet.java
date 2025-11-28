package com.moviebooking.servlet;

import com.moviebooking.dao.BookingDAO;
import com.moviebooking.model.Booking;
import com.moviebooking.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.UUID;

@WebServlet("/payment")
public class PaymentServlet extends HttpServlet {
    private BookingDAO bookingDAO = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (User) (session != null ? session.getAttribute("user") : null);
        
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        String bookingIdStr = request.getParameter("bookingId");
        
        if (bookingIdStr == null) {
            response.sendRedirect(request.getContextPath() + "/bookings");
            return;
        }
        
        try {
            long bookingId = Long.parseLong(bookingIdStr);
            Booking booking = bookingDAO.findById(bookingId);
            
            if (booking == null || booking.getUserId() != user.getId()) {
                response.sendRedirect(request.getContextPath() + "/bookings");
                return;
            }
            
            request.setAttribute("booking", booking);
            request.getRequestDispatcher("/WEB-INF/jsp/payment.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/bookings");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error loading payment page");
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
        
        String bookingIdStr = request.getParameter("bookingId");
        String cardNumber = request.getParameter("cardNumber");
        String expiryDate = request.getParameter("expiryDate");
        String cvv = request.getParameter("cvv");
        String cardHolder = request.getParameter("cardHolder");
        
        // Validate inputs
        if (bookingIdStr == null || cardNumber == null || expiryDate == null || 
            cvv == null || cardHolder == null) {
            request.setAttribute("error", "All fields are required");
            doGet(request, response);
            return;
        }
        
        try {
            long bookingId = Long.parseLong(bookingIdStr);
            Booking booking = bookingDAO.findById(bookingId);
            
            if (booking == null || booking.getUserId() != user.getId()) {
                response.sendRedirect(request.getContextPath() + "/bookings");
                return;
            }
            
            // Simulate payment processing
            String transactionId = "TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            
            booking.setPaymentStatus("paid");
            booking.setTransactionId(transactionId);
            bookingDAO.update(booking);
            
            // Redirect to bookings page with success
            response.sendRedirect(request.getContextPath() + "/bookings");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Payment processing failed. Please try again.");
            doGet(request, response);
        }
    }
}

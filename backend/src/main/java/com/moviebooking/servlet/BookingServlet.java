package com.moviebooking.servlet;

import com.google.gson.Gson;
import com.moviebooking.dao.BookingDAO;
import com.moviebooking.model.Booking;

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

@WebServlet("/api/bookings/*")
public class BookingServlet extends HttpServlet {
    private BookingDAO bookingDAO = new BookingDAO();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String pathInfo = request.getPathInfo();
            String userId = request.getParameter("userId");
            String movieId = request.getParameter("movieId");
            String showId = request.getParameter("showId");
            String bookedSeats = request.getParameter("bookedSeats");

            // Special endpoint to get booked seats for a show
            if (showId != null && "true".equals(bookedSeats)) {
                List<Booking> bookings = bookingDAO.findByShowId(Long.parseLong(showId));

                // Filter only paid bookings and extract seats
                List<String> allBookedSeats = new java.util.ArrayList<>();
                for (Booking booking : bookings) {
                    // Only include seats from paid bookings
                    if ("paid".equalsIgnoreCase(booking.getPaymentStatus()) &&
                            !"cancelled".equalsIgnoreCase(booking.getStatus())) {
                        String seatsJson = booking.getSeats();
                        if (seatsJson != null && !seatsJson.isEmpty()) {
                            // Parse JSON array of seats
                            try {
                                com.google.gson.JsonArray seatsArray = gson.fromJson(seatsJson,
                                        com.google.gson.JsonArray.class);
                                for (int i = 0; i < seatsArray.size(); i++) {
                                    allBookedSeats.add(seatsArray.get(i).getAsString());
                                }
                            } catch (Exception e) {
                                // If parsing fails, try to split by comma (fallback)
                                String[] seats = seatsJson.replace("[", "").replace("]", "").replace("\"", "")
                                        .split(",");
                                for (String seat : seats) {
                                    if (!seat.trim().isEmpty()) {
                                        allBookedSeats.add(seat.trim());
                                    }
                                }
                            }
                        }
                    }
                }
                out.print(gson.toJson(allBookedSeats));
            } else if (userId != null) {
                List<Booking> bookings = bookingDAO.findByUserId(Long.parseLong(userId));
                out.print(gson.toJson(bookings));
            } else if (movieId != null) {
                List<Booking> bookings = bookingDAO.findByMovieId(Long.parseLong(movieId));
                out.print(gson.toJson(bookings));
            } else if (pathInfo != null && pathInfo.length() > 1) {
                Long bookingId = Long.parseLong(pathInfo.substring(1));
                Booking booking = bookingDAO.findById(bookingId);
                if (booking != null) {
                    out.print(gson.toJson(booking));
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print("{\"error\": \"Booking not found\"}");
                }
            } else {
                List<Booking> bookings = bookingDAO.findAll();
                out.print(gson.toJson(bookings));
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

            // Parse JSON to intermediate object to handle date conversion
            com.google.gson.JsonObject jsonObject = gson.fromJson(sb.toString(), com.google.gson.JsonObject.class);

            Booking booking = new Booking();
            booking.setMovieId(jsonObject.has("movieId") ? jsonObject.get("movieId").getAsLong() : null);
            booking.setMovieTitle(jsonObject.has("movieTitle") ? jsonObject.get("movieTitle").getAsString() : null);
            booking.setUserId(jsonObject.has("userId") ? jsonObject.get("userId").getAsLong() : null);
            booking.setUserName(jsonObject.has("userName") ? jsonObject.get("userName").getAsString() : null);
            booking.setTheaterId(jsonObject.has("theaterId") ? jsonObject.get("theaterId").getAsLong() : null);
            booking.setTheaterName(jsonObject.has("theaterName") ? jsonObject.get("theaterName").getAsString() : null);
            booking.setShowId(jsonObject.has("showId") ? jsonObject.get("showId").getAsLong() : null);
            booking.setShowTime(jsonObject.has("showTime") ? jsonObject.get("showTime").getAsString() : null);

            // Parse showDate manually - handle multiple formats
            if (jsonObject.has("showDate") && !jsonObject.get("showDate").isJsonNull()) {
                String showDateStr = jsonObject.get("showDate").getAsString();
                try {
                    // Try yyyy-MM-dd format first
                    booking.setShowDate(java.sql.Date.valueOf(showDateStr));
                } catch (IllegalArgumentException e) {
                    // Try parsing other formats like "Nov 20, 2025"
                    try {
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMM dd, yyyy");
                        java.util.Date parsedDate = sdf.parse(showDateStr);
                        booking.setShowDate(new java.sql.Date(parsedDate.getTime()));
                    } catch (Exception ex) {
                        // If all else fails, use current date
                        booking.setShowDate(new java.sql.Date(System.currentTimeMillis()));
                    }
                }
            }

            booking.setSeats(jsonObject.has("seats") ? jsonObject.get("seats").getAsString() : null);
            booking.setNumberOfTickets(
                    jsonObject.has("numberOfTickets") ? jsonObject.get("numberOfTickets").getAsInt() : 0);
            booking.setBasePrice(jsonObject.has("basePrice") ? jsonObject.get("basePrice").getAsDouble() : 0.0);
            booking.setCouponCode(jsonObject.has("couponCode") ? jsonObject.get("couponCode").getAsString() : "");
            booking.setDiscount(jsonObject.has("discount") ? jsonObject.get("discount").getAsDouble() : 0.0);
            booking.setTotalPrice(jsonObject.has("totalPrice") ? jsonObject.get("totalPrice").getAsDouble() : 0.0);

            // Set default status if not provided
            if (jsonObject.has("status")) {
                booking.setStatus(jsonObject.get("status").getAsString());
            } else {
                booking.setStatus("confirmed");
            }

            if (jsonObject.has("paymentStatus")) {
                booking.setPaymentStatus(jsonObject.get("paymentStatus").getAsString());
            } else {
                booking.setPaymentStatus("pending");
            }

            if (jsonObject.has("transactionId")) {
                booking.setTransactionId(jsonObject.get("transactionId").getAsString());
            }

            Long bookingId = bookingDAO.create(booking);
            booking.setId(bookingId);

            out.print(gson.toJson(booking));
            response.setStatus(HttpServletResponse.SC_CREATED);
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\": \"Database error: " + e.getMessage() + "\"}");
            e.printStackTrace();
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"Invalid request: " + e.getMessage() + "\"}");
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
                out.print("{\"error\": \"Booking ID required\"}");
                return;
            }

            Long bookingId = Long.parseLong(pathInfo.substring(1));

            StringBuilder sb = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            // Parse JSON manually to avoid date parsing issues
            com.google.gson.JsonObject jsonObject = gson.fromJson(sb.toString(), com.google.gson.JsonObject.class);

            // Get current booking first
            Booking booking = bookingDAO.findById(bookingId);
            if (booking == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"error\": \"Booking not found\"}");
                return;
            }

            // Update only the fields that are provided
            if (jsonObject.has("status")) {
                booking.setStatus(jsonObject.get("status").getAsString());
            }
            if (jsonObject.has("paymentStatus")) {
                booking.setPaymentStatus(jsonObject.get("paymentStatus").getAsString());
            }
            if (jsonObject.has("transactionId")) {
                booking.setTransactionId(jsonObject.get("transactionId").getAsString());
            }

            int updated = bookingDAO.update(booking);
            if (updated > 0) {
                // Return the updated booking
                booking = bookingDAO.findById(bookingId);
                out.print(gson.toJson(booking));
                response.setStatus(HttpServletResponse.SC_OK);
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"error\": \"Failed to update booking\"}");
            }
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\": \"Database error: " + e.getMessage() + "\"}");
            e.printStackTrace();
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"Invalid request: " + e.getMessage() + "\"}");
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
                out.print("{\"error\": \"Booking ID required\"}");
                return;
            }

            Long bookingId = Long.parseLong(pathInfo.substring(1));
            int deleted = bookingDAO.delete(bookingId);

            if (deleted > 0) {
                response.setStatus(HttpServletResponse.SC_NO_CONTENT);
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"error\": \"Booking not found\"}");
            }
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\": \"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }
}

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.moviebooking.model.Booking" %>
<%@ page import="com.moviebooking.model.Movie" %>
<%@ page import="com.moviebooking.model.Show" %>
<%@ page import="com.moviebooking.model.Theater" %>
<%@ page import="com.moviebooking.model.User" %>
<%@ page import="com.google.gson.Gson" %>
<%@ page import="com.google.gson.reflect.TypeToken" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    
    List<Map<String, Object>> bookingDetails = (List<Map<String, Object>>) request.getAttribute("bookingDetails");
%>
<jsp:include page="header.jsp">
    <jsp:param name="title" value="My Bookings - Movie Booking System" />
</jsp:include>

<div class="bookings-page">
    <h1>My Bookings</h1>
    
    <% if (bookingDetails != null && !bookingDetails.isEmpty()) { %>
        <div class="bookings-list">
            <% for (Map<String, Object> detail : bookingDetails) {
                Booking booking = (Booking) detail.get("booking");
                Movie movie = (Movie) detail.get("movie");
                Show show = (Show) detail.get("show");
                Theater theater = (Theater) detail.get("theater");
                
                List<String> seats = null;
                try {
                    seats = new Gson().fromJson(booking.getSeats(), new TypeToken<List<String>>(){}.getType());
                } catch (Exception e) {
                    seats = new java.util.ArrayList<>();
                }
            %>
                <div class="booking-card">
                    <div class="booking-movie-poster">
                        <img src="<%=movie.getPosterUrl()%>" alt="<%=movie.getTitle()%>">
                    </div>
                    <div class="booking-details">
                        <h3><%=movie.getTitle()%></h3>
                        <p><strong>Booking ID:</strong> <%=booking.getId()%></p>
                        <p><strong>Theater:</strong> <%=theater.getName()%></p>
                        <p><strong>Location:</strong> <%=theater.getLocation()%></p>
                        <p><strong>Date:</strong> <%=booking.getBookingDate()%></p>
                        <p><strong>Show Time:</strong> <%=show.getShowTime()%></p>
                        <p><strong>Seats:</strong> <%=seats != null ? String.join(", ", seats) : "N/A"%></p>
                        <p><strong>Total Price:</strong> $<%=String.format("%.2f", booking.getTotalPrice())%></p>
                        <p>
                            <strong>Status:</strong> 
                            <span class="status-badge status-<%=booking.getStatus()%>">
                                <%=booking.getStatus().toUpperCase()%>
                            </span>
                        </p>
                        <p>
                            <strong>Payment:</strong> 
                            <span class="status-badge status-<%=booking.getPaymentStatus()%>">
                                <%=booking.getPaymentStatus().toUpperCase()%>
                            </span>
                        </p>
                        
                        <% if ("pending".equals(booking.getPaymentStatus())) { %>
                            <form action="${pageContext.request.contextPath}/payment" method="post" style="margin-top: 10px;">
                                <input type="hidden" name="bookingId" value="<%=booking.getId()%>">
                                <button type="submit" class="btn btn-primary">Pay Now</button>
                            </form>
                        <% } %>
                    </div>
                </div>
            <% } %>
        </div>
    <% } else { %>
        <div class="no-bookings">
            <p>You haven't made any bookings yet.</p>
            <a href="${pageContext.request.contextPath}/home" class="btn btn-primary">Browse Movies</a>
        </div>
    <% } %>
</div>

<jsp:include page="footer.jsp" />

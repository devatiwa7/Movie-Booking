<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.moviebooking.model.Show" %>
<%@ page import="com.moviebooking.model.Movie" %>
<%@ page import="com.moviebooking.model.Theater" %>
<%@ page import="com.moviebooking.model.User" %>
<%@ page import="java.util.List" %>
<%
    Show show = (Show) request.getAttribute("show");
    Movie movie = (Movie) request.getAttribute("movie");
    Theater theater = (Theater) request.getAttribute("theater");
    List<String> bookedSeats = (List<String>) request.getAttribute("bookedSeats");
    User user = (User) session.getAttribute("user");
    
    // Redirect to login if not authenticated
    if (user == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>
<jsp:include page="header.jsp">
    <jsp:param name="title" value="Seat Selection - Movie Booking System" />
</jsp:include>

<div class="seat-selection-page">
    <% if (show != null && movie != null && theater != null) { %>
        <div class="booking-header">
            <h1><%=movie.getTitle()%></h1>
            <div class="booking-info">
                <p><strong>Theater:</strong> <%=theater.getName()%> (<%=theater.getLocation()%>)</p>
                <p><strong>Show Time:</strong> <%=show.getShowDate()%> at <%=show.getShowTime()%></p>
                <p><strong>Price:</strong> $<%=String.format("%.2f", show.getPrice())%> per seat</p>
            </div>
        </div>
        
        <div class="screen-section">
            <div class="screen">SCREEN</div>
        </div>
        
        <div class="seat-legend">
            <div class="legend-item">
                <span class="seat available"></span> Available
            </div>
            <div class="legend-item">
                <span class="seat selected"></span> Selected
            </div>
            <div class="legend-item">
                <span class="seat booked"></span> Booked
            </div>
        </div>
        
        <div class="seats-container" id="seatsContainer">
            <% 
                String[] rows = {"A", "B", "C", "D", "E", "F", "G", "H"};
                int seatsPerRow = 10;
                
                for (String row : rows) {
            %>
                <div class="seat-row">
                    <span class="row-label"><%=row%></span>
                    <div class="seats">
                        <% for (int i = 1; i <= seatsPerRow; i++) {
                            String seatNumber = row + i;
                            boolean isBooked = bookedSeats != null && bookedSeats.contains(seatNumber);
                        %>
                            <button type="button" 
                                    class="seat <%=isBooked ? "booked" : "available"%>" 
                                    data-seat="<%=seatNumber%>"
                                    <%=isBooked ? "disabled" : ""%>
                                    onclick="toggleSeat(this)">
                                <%=i%>
                            </button>
                        <% } %>
                    </div>
                </div>
            <% } %>
        </div>
        
        <div class="booking-summary" data-seat-price="<%=show.getPrice()%>">
            <div class="selected-seats-info">
                <p><strong>Selected Seats:</strong> <span id="selectedSeatsDisplay">None</span></p>
                <p><strong>Total Amount:</strong> $<span id="totalAmount">0.00</span></p>
            </div>
            
            <form action="${pageContext.request.contextPath}/bookings" method="post" id="bookingForm">
                <input type="hidden" name="showId" value="<%=show.getId()%>">
                <input type="hidden" name="userId" value="<%=user.getId()%>">
                <input type="hidden" name="seats" id="seatsInput">
                <input type="hidden" name="totalPrice" id="totalPriceInput">
                
                <button type="submit" class="btn btn-primary btn-large" id="proceedBtn" disabled>
                    Proceed to Payment
                </button>
            </form>
        </div>
        
        <script>
            const seatPrice = parseFloat(document.querySelector('.booking-summary').getAttribute('data-seat-price'));
            let selectedSeats = [];
            
            function toggleSeat(button) {
                const seatNumber = button.getAttribute('data-seat');
                
                if (button.classList.contains('selected')) {
                    button.classList.remove('selected');
                    button.classList.add('available');
                    selectedSeats = selectedSeats.filter(s => s !== seatNumber);
                } else {
                    button.classList.remove('available');
                    button.classList.add('selected');
                    selectedSeats.push(seatNumber);
                }
                
                updateBookingSummary();
            }
            
            function updateBookingSummary() {
                const selectedSeatsDisplay = document.getElementById('selectedSeatsDisplay');
                const totalAmount = document.getElementById('totalAmount');
                const seatsInput = document.getElementById('seatsInput');
                const totalPriceInput = document.getElementById('totalPriceInput');
                const proceedBtn = document.getElementById('proceedBtn');
                
                if (selectedSeats.length === 0) {
                    selectedSeatsDisplay.textContent = 'None';
                    totalAmount.textContent = '0.00';
                    proceedBtn.disabled = true;
                } else {
                    selectedSeatsDisplay.textContent = selectedSeats.join(', ');
                    const total = selectedSeats.length * seatPrice;
                    totalAmount.textContent = total.toFixed(2);
                    seatsInput.value = JSON.stringify(selectedSeats);
                    totalPriceInput.value = total.toFixed(2);
                    proceedBtn.disabled = false;
                }
            }
        </script>
    <% } else { %>
        <div class="error-message">
            <h2>Show not found</h2>
            <p><a href="${pageContext.request.contextPath}/home">Return to home</a></p>
        </div>
    <% } %>
</div>

<jsp:include page="footer.jsp" />

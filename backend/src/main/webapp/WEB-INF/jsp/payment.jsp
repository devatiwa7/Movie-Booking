<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.moviebooking.model.Booking" %>
<%
    Booking booking = (Booking) request.getAttribute("booking");
    if (booking == null) {
        response.sendRedirect(request.getContextPath() + "/bookings");
        return;
    }
%>
<jsp:include page="header.jsp">
    <jsp:param name="title" value="Payment - Movie Booking System" />
</jsp:include>

<div class="payment-page">
    <div class="payment-container">
        <h1>Complete Payment</h1>
        
        <div class="booking-summary">
            <h3>Booking Summary</h3>
            <p><strong>Booking ID:</strong> <%=booking.getId()%></p>
            <p><strong>Total Amount:</strong> $<%=String.format("%.2f", booking.getTotalPrice())%></p>
        </div>
        
        <% if (request.getAttribute("error") != null) { %>
            <div class="alert alert-error">
                <%= request.getAttribute("error") %>
            </div>
        <% } %>
        
        <form action="${pageContext.request.contextPath}/payment" method="post" id="paymentForm">
            <input type="hidden" name="bookingId" value="<%=booking.getId()%>">
            
            <div class="form-group">
                <label for="cardNumber">Card Number:</label>
                <input type="text" id="cardNumber" name="cardNumber" required 
                       placeholder="1234 5678 9012 3456" class="form-control"
                       pattern="[0-9\s]{13,19}" maxlength="19">
            </div>
            
            <div class="form-row">
                <div class="form-group">
                    <label for="expiryDate">Expiry Date:</label>
                    <input type="text" id="expiryDate" name="expiryDate" required 
                           placeholder="MM/YY" class="form-control"
                           pattern="[0-9]{2}/[0-9]{2}" maxlength="5">
                </div>
                
                <div class="form-group">
                    <label for="cvv">CVV:</label>
                    <input type="text" id="cvv" name="cvv" required 
                           placeholder="123" class="form-control"
                           pattern="[0-9]{3,4}" maxlength="4">
                </div>
            </div>
            
            <div class="form-group">
                <label for="cardHolder">Card Holder Name:</label>
                <input type="text" id="cardHolder" name="cardHolder" required 
                       placeholder="John Doe" class="form-control">
            </div>
            
            <button type="submit" class="btn btn-primary btn-block btn-large">
                Pay $<%=String.format("%.2f", booking.getTotalPrice())%>
            </button>
        </form>
        
        <div class="payment-footer">
            <p>Your payment information is secure and encrypted.</p>
        </div>
    </div>
</div>

<jsp:include page="footer.jsp" />

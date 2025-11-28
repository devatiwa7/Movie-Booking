<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.moviebooking.model.User" %>
<%@ page import="com.moviebooking.model.Movie" %>
<%@ page import="com.moviebooking.model.Theater" %>
<%@ page import="com.moviebooking.model.Show" %>
<%@ page import="com.moviebooking.model.Booking" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null || !"admin".equals(user.getRole())) {
        response.sendRedirect(request.getContextPath() + "/home");
        return;
    }
    
    List<Movie> movies = (List<Movie>) request.getAttribute("movies");
    List<Theater> theaters = (List<Theater>) request.getAttribute("theaters");
    List<Show> shows = (List<Show>) request.getAttribute("shows");
    List<Booking> bookings = (List<Booking>) request.getAttribute("bookings");
    String activeTab = request.getParameter("tab") != null ? request.getParameter("tab") : "movies";
%>
<jsp:include page="header.jsp">
    <jsp:param name="title" value="Admin Dashboard - Movie Booking System" />
</jsp:include>

<div class="admin-page">
    <h1>Admin Dashboard</h1>
    
    <% if (request.getAttribute("success") != null) { %>
        <div class="alert alert-success">
            <%= request.getAttribute("success") %>
        </div>
    <% } %>
    
    <% if (request.getAttribute("error") != null) { %>
        <div class="alert alert-error">
            <%= request.getAttribute("error") %>
        </div>
    <% } %>
    
    <div class="admin-tabs">
        <button class="tab-btn <%="movies".equals(activeTab) ? "active" : ""%>" 
                onclick="switchTab('movies')">Movies</button>
        <button class="tab-btn <%="theaters".equals(activeTab) ? "active" : ""%>" 
                onclick="switchTab('theaters')">Theaters</button>
        <button class="tab-btn <%="shows".equals(activeTab) ? "active" : ""%>" 
                onclick="switchTab('shows')">Shows</button>
        <button class="tab-btn <%="bookings".equals(activeTab) ? "active" : ""%>" 
                onclick="switchTab('bookings')">All Bookings</button>
    </div>
    
    <!-- Movies Tab -->
    <div id="movies-tab" class="tab-content <%="movies".equals(activeTab) ? "active" : ""%>">
        <div class="tab-header">
            <h2>Movies Management</h2>
            <button class="btn btn-primary" onclick="showAddMovieForm()">Add New Movie</button>
        </div>
        
        <div id="addMovieForm" class="form-container" style="display:none;">
            <h3>Add New Movie</h3>
            <form action="${pageContext.request.contextPath}/admin/movies" method="post">
                <div class="form-group">
                    <label>Title:</label>
                    <input type="text" name="title" required class="form-control">
                </div>
                <div class="form-group">
                    <label>Genre:</label>
                    <input type="text" name="genre" required class="form-control">
                </div>
                <div class="form-group">
                    <label>Duration (minutes):</label>
                    <input type="number" name="duration" required class="form-control">
                </div>
                <div class="form-group">
                    <label>Language:</label>
                    <input type="text" name="language" required class="form-control">
                </div>
                <div class="form-group">
                    <label>Rating (0-10):</label>
                    <input type="number" step="0.1" min="0" max="10" name="rating" required class="form-control">
                </div>
                <div class="form-group">
                    <label>Description:</label>
                    <textarea name="description" required class="form-control" rows="3"></textarea>
                </div>
                <div class="form-group">
                    <label>Cast (comma-separated):</label>
                    <input type="text" name="cast" required class="form-control">
                </div>
                <div class="form-group">
                    <label>Poster URL:</label>
                    <input type="url" name="posterUrl" required class="form-control">
                </div>
                <button type="submit" class="btn btn-primary">Add Movie</button>
                <button type="button" class="btn btn-secondary" onclick="hideAddMovieForm()">Cancel</button>
            </form>
        </div>
        
        <table class="admin-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Title</th>
                    <th>Genre</th>
                    <th>Duration</th>
                    <th>Language</th>
                    <th>Rating</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <% if (movies != null) {
                    for (Movie movie : movies) { %>
                        <tr>
                            <td><%=movie.getId()%></td>
                            <td><%=movie.getTitle()%></td>
                            <td><%=movie.getGenre()%></td>
                            <td><%=movie.getDuration()%> mins</td>
                            <td><%=movie.getLanguage()%></td>
                            <td><%=String.format("%.1f", movie.getRating())%></td>
                            <td>
                                <form action="${pageContext.request.contextPath}/admin/movies/<%=movie.getId()%>" 
                                      method="post" style="display:inline;">
                                    <input type="hidden" name="_method" value="DELETE">
                                    <button type="submit" class="btn btn-danger btn-sm" 
                                            onclick="return confirm('Delete this movie?')">Delete</button>
                                </form>
                            </td>
                        </tr>
                <% } } %>
            </tbody>
        </table>
    </div>
    
    <!-- Theaters Tab -->
    <div id="theaters-tab" class="tab-content <%="theaters".equals(activeTab) ? "active" : ""%>">
        <div class="tab-header">
            <h2>Theaters Management</h2>
            <button class="btn btn-primary" onclick="showAddTheaterForm()">Add New Theater</button>
        </div>
        
        <div id="addTheaterForm" class="form-container" style="display:none;">
            <h3>Add New Theater</h3>
            <form action="${pageContext.request.contextPath}/admin/theaters" method="post">
                <div class="form-group">
                    <label>Name:</label>
                    <input type="text" name="name" required class="form-control">
                </div>
                <div class="form-group">
                    <label>Location:</label>
                    <input type="text" name="location" required class="form-control">
                </div>
                <div class="form-group">
                    <label>Total Seats:</label>
                    <input type="number" name="totalSeats" required class="form-control">
                </div>
                <button type="submit" class="btn btn-primary">Add Theater</button>
                <button type="button" class="btn btn-secondary" onclick="hideAddTheaterForm()">Cancel</button>
            </form>
        </div>
        
        <table class="admin-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Location</th>
                    <th>Total Seats</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <% if (theaters != null) {
                    for (Theater theater : theaters) { %>
                        <tr>
                            <td><%=theater.getId()%></td>
                            <td><%=theater.getName()%></td>
                            <td><%=theater.getLocation()%></td>
                            <td><%=theater.getTotalSeats()%></td>
                            <td>
                                <form action="${pageContext.request.contextPath}/admin/theaters/<%=theater.getId()%>" 
                                      method="post" style="display:inline;">
                                    <input type="hidden" name="_method" value="DELETE">
                                    <button type="submit" class="btn btn-danger btn-sm" 
                                            onclick="return confirm('Delete this theater?')">Delete</button>
                                </form>
                            </td>
                        </tr>
                <% } } %>
            </tbody>
        </table>
    </div>
    
    <!-- Shows Tab -->
    <div id="shows-tab" class="tab-content <%="shows".equals(activeTab) ? "active" : ""%>">
        <div class="tab-header">
            <h2>Shows Management</h2>
            <button class="btn btn-primary" onclick="showAddShowForm()">Add New Show</button>
        </div>
        
        <div id="addShowForm" class="form-container" style="display:none;">
            <h3>Add New Show</h3>
            <form action="${pageContext.request.contextPath}/admin/shows" method="post">
                <div class="form-group">
                    <label>Movie:</label>
                    <select name="movieId" required class="form-control">
                        <% if (movies != null) {
                            for (Movie movie : movies) { %>
                                <option value="<%=movie.getId()%>"><%=movie.getTitle()%></option>
                        <% } } %>
                    </select>
                </div>
                <div class="form-group">
                    <label>Theater:</label>
                    <select name="theaterId" required class="form-control">
                        <% if (theaters != null) {
                            for (Theater theater : theaters) { %>
                                <option value="<%=theater.getId()%>"><%=theater.getName()%></option>
                        <% } } %>
                    </select>
                </div>
                <div class="form-group">
                    <label>Show Date:</label>
                    <input type="date" name="showDate" required class="form-control">
                </div>
                <div class="form-group">
                    <label>Show Time:</label>
                    <input type="time" name="showTime" required class="form-control">
                </div>
                <div class="form-group">
                    <label>Price:</label>
                    <input type="number" step="0.01" name="price" required class="form-control">
                </div>
                <button type="submit" class="btn btn-primary">Add Show</button>
                <button type="button" class="btn btn-secondary" onclick="hideAddShowForm()">Cancel</button>
            </form>
        </div>
        
        <table class="admin-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Movie ID</th>
                    <th>Theater ID</th>
                    <th>Date</th>
                    <th>Time</th>
                    <th>Price</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <% if (shows != null) {
                    for (Show show : shows) { %>
                        <tr>
                            <td><%=show.getId()%></td>
                            <td><%=show.getMovieId()%></td>
                            <td><%=show.getTheaterId()%></td>
                            <td><%=show.getShowDate()%></td>
                            <td><%=show.getShowTime()%></td>
                            <td>$<%=String.format("%.2f", show.getPrice())%></td>
                            <td>
                                <form action="${pageContext.request.contextPath}/admin/shows/<%=show.getId()%>" 
                                      method="post" style="display:inline;">
                                    <input type="hidden" name="_method" value="DELETE">
                                    <button type="submit" class="btn btn-danger btn-sm" 
                                            onclick="return confirm('Delete this show?')">Delete</button>
                                </form>
                            </td>
                        </tr>
                <% } } %>
            </tbody>
        </table>
    </div>
    
    <!-- Bookings Tab -->
    <div id="bookings-tab" class="tab-content <%="bookings".equals(activeTab) ? "active" : ""%>">
        <h2>All Bookings</h2>
        <table class="admin-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>User ID</th>
                    <th>Show ID</th>
                    <th>Seats</th>
                    <th>Total Price</th>
                    <th>Status</th>
                    <th>Payment</th>
                    <th>Date</th>
                </tr>
            </thead>
            <tbody>
                <% if (bookings != null) {
                    for (Booking booking : bookings) { %>
                        <tr>
                            <td><%=booking.getId()%></td>
                            <td><%=booking.getUserId()%></td>
                            <td><%=booking.getShowId()%></td>
                            <td><%=booking.getSeats()%></td>
                            <td>$<%=String.format("%.2f", booking.getTotalPrice())%></td>
                            <td><span class="status-badge status-<%=booking.getStatus()%>"><%=booking.getStatus()%></span></td>
                            <td><span class="status-badge status-<%=booking.getPaymentStatus()%>"><%=booking.getPaymentStatus()%></span></td>
                            <td><%=booking.getBookingDate()%></td>
                        </tr>
                <% } } %>
            </tbody>
        </table>
    </div>
</div>

<script>
function switchTab(tabName) {
    window.location.href = '${pageContext.request.contextPath}/admin?tab=' + tabName;
}

function showAddMovieForm() {
    document.getElementById('addMovieForm').style.display = 'block';
}

function hideAddMovieForm() {
    document.getElementById('addMovieForm').style.display = 'none';
}

function showAddTheaterForm() {
    document.getElementById('addTheaterForm').style.display = 'block';
}

function hideAddTheaterForm() {
    document.getElementById('addTheaterForm').style.display = 'none';
}

function showAddShowForm() {
    document.getElementById('addShowForm').style.display = 'block';
}

function hideAddShowForm() {
    document.getElementById('addShowForm').style.display = 'none';
}
</script>

<jsp:include page="footer.jsp" />

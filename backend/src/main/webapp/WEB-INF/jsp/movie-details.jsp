<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.moviebooking.model.Movie" %>
<%@ page import="com.moviebooking.model.Show" %>
<%@ page import="com.moviebooking.model.Theater" %>
<%@ page import="com.google.gson.Gson" %>
<%@ page import="com.google.gson.reflect.TypeToken" %>
<%
    Movie movie = (Movie) request.getAttribute("movie");
    Map<Theater, List<Show>> theaterShows = (Map<Theater, List<Show>>) request.getAttribute("theaterShows");
    
    List<String> cast = null;
    if (movie != null) {
        try {
            cast = new Gson().fromJson(movie.getCast(), new TypeToken<List<String>>(){}.getType());
        } catch (Exception e) {
            cast = new java.util.ArrayList<>();
        }
    }
%>
<jsp:include page="header.jsp">
    <jsp:param name="title" value="${movie != null ? movie.title : 'Movie Details'} - Movie Booking System" />
</jsp:include>

<% if (movie != null) { %>
<div class="movie-details-page">
    <div class="movie-banner">
        <img src="<%=movie.getPosterUrl()%>" alt="<%=movie.getTitle()%>">
        <div class="movie-details-info">
            <h1><%=movie.getTitle()%></h1>
            <div class="movie-meta">
                <span class="genre"><%=movie.getGenre()%></span>
                <span class="rating">
                    <span class="star">★</span> 
                    <%=String.format("%.1f", movie.getRating())%>/10
                </span>
                <span class="duration"><%=movie.getDuration()%> mins</span>
                <span class="language"><%=movie.getLanguage()%></span>
            </div>
            <p class="description"><%=movie.getDescription()%></p>
            
            <% if (cast != null && !cast.isEmpty()) { %>
            <div class="cast-section">
                <h3>Cast</h3>
                <div class="cast-list">
                    <% for (String actor : cast) { %>
                        <span class="cast-member"><%=actor%></span>
                    <% } %>
                </div>
            </div>
            <% } %>
        </div>
    </div>
    
    <div class="shows-section">
        <h2>Available Shows</h2>
        
        <% if (theaterShows != null && !theaterShows.isEmpty()) {
            for (Map.Entry<Theater, List<Show>> entry : theaterShows.entrySet()) {
                Theater theater = entry.getKey();
                List<Show> shows = entry.getValue();
        %>
            <div class="theater-shows">
                <h3><%=theater.getName()%></h3>
                <p class="theater-location"><%=theater.getLocation()%></p>
                
                <div class="show-times">
                    <% for (Show show : shows) { %>
                        <a href="${pageContext.request.contextPath}/seat-selection?showId=<%=show.getId()%>" 
                           class="show-time-btn">
                            <%=show.getShowTime()%>
                            <span class="show-price">$<%=String.format("%.2f", show.getPrice())%></span>
                        </a>
                    <% } %>
                </div>
            </div>
        <% 
            }
        } else { 
        %>
            <p class="no-shows">No shows available for this movie at the moment.</p>
        <% } %>
    </div>
</div>
<% } else { %>
    <div class="error-message">
        <h2>Movie not found</h2>
        <p><a href="${pageContext.request.contextPath}/home">Return to home</a></p>
    </div>
<% } %>

<jsp:include page="footer.jsp" />

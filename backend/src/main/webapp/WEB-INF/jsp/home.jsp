<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.moviebooking.model.Movie" %>
<%@ page import="com.google.gson.Gson" %>
<%@ page import="com.google.gson.reflect.TypeToken" %>
<%
    List<Movie> movies = (List<Movie>) request.getAttribute("movies");
    String searchQuery = request.getParameter("search") != null ? request.getParameter("search") : "";
%>
<jsp:include page="header.jsp">
    <jsp:param name="title" value="Home - Movie Booking System" />
</jsp:include>

<div class="home-page">
    <div class="hero-section">
        <div class="hero-content">
            <div class="hero-badge">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                    <path d="M18 4L20 8H17L15 4H13L15 8H12L10 4H8L10 8H7L5 4H4C2.9 4 2.01 4.9 2.01 6L2 18C2 19.1 2.9 20 4 20H20C21.1 20 22 19.1 22 18V4H18Z" fill="currentColor"/>
                </svg>
                Now Showing
            </div>
            <h1>Book Your Movie Tickets</h1>
            <p>Discover the latest blockbusters and reserve your perfect seats</p>
            <div class="hero-stats">
                <div class="stat">
                    <span class="stat-number"><%= movies != null ? movies.size() : 0 %></span>
                    <span class="stat-label">Movies Available</span>
                </div>
                <div class="stat-divider"></div>
                <div class="stat">
                    <span class="stat-number">50+</span>
                    <span class="stat-label">Theaters</span>
                </div>
                <div class="stat-divider"></div>
                <div class="stat">
                    <span class="stat-number">1000+</span>
                    <span class="stat-label">Happy Customers</span>
                </div>
            </div>
        </div>
    </div>
    
    <div class="search-section">
        <form action="${pageContext.request.contextPath}/home" method="get" class="search-form">
            <div class="search-wrapper">
                <svg class="search-icon" width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                    <path d="M15.5 14H14.71L14.43 13.73C15.41 12.59 16 11.11 16 9.5C16 5.91 13.09 3 9.5 3C5.91 3 3 5.91 3 9.5C3 13.09 5.91 16 9.5 16C11.11 16 12.59 15.41 13.73 14.43L14 14.71V15.5L19 20.49L20.49 19L15.5 14ZM9.5 14C7.01 14 5 11.99 5 9.5C5 7.01 7.01 5 9.5 5C11.99 5 14 7.01 14 9.5C14 11.99 11.99 14 9.5 14Z" fill="currentColor"/>
                </svg>
                <input type="text" name="search" value="<%=searchQuery%>" 
                       placeholder="Search movies by title or genre..." class="search-input">
                <button type="submit" class="btn btn-primary search-btn">
                    <span>Search</span>
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <path d="M12 4L10.59 5.41L16.17 11H4V13H16.17L10.59 18.59L12 20L20 12L12 4Z" fill="currentColor"/>
                    </svg>
                </button>
            </div>
        </form>
    </div>
    
    <div class="movies-section">
        <div class="section-header">
            <h2>
                <svg width="28" height="28" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                    <path d="M18 4L20 8H17L15 4H13L15 8H12L10 4H8L10 8H7L5 4H4C2.9 4 2.01 4.9 2.01 6L2 18C2 19.1 2.9 20 4 20H20C21.1 20 22 19.1 22 18V4H18Z" fill="url(#gradient3)"/>
                    <defs>
                        <linearGradient id="gradient3" x1="2" y1="4" x2="22" y2="20">
                            <stop offset="0%" stop-color="#667eea"/>
                            <stop offset="100%" stop-color="#764ba2"/>
                        </linearGradient>
                    </defs>
                </svg>
                Now Playing
            </h2>
            <% if (searchQuery != null && !searchQuery.isEmpty()) { %>
                <p class="search-results-text">
                    Showing results for "<strong><%=searchQuery%></strong>"
                </p>
            <% } %>
        </div>
        
        <div class="movies-grid">
            <% if (movies != null && !movies.isEmpty()) {
                for (Movie movie : movies) {
                    List<String> cast = null;
                    try {
                        cast = new Gson().fromJson(movie.getCast(), new TypeToken<List<String>>(){}.getType());
                    } catch (Exception e) {
                        cast = new java.util.ArrayList<String>();
                    }
            %>
                <div class="movie-card">
                    <div class="movie-poster">
                        <img src="<%=movie.getImage()%>" alt="<%=movie.getTitle()%>">
                        <div class="movie-overlay">
                            <a href="${pageContext.request.contextPath}/movie-details?id=<%=movie.getId()%>" class="btn btn-primary overlay-btn">
                                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path d="M8 5V19L19 12L8 5Z" fill="currentColor"/>
                                </svg>
                                Book Now
                            </a>
                        </div>
                        <div class="movie-rating-badge">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                                <path d="M12 17.27L18.18 21L16.54 13.97L22 9.24L14.81 8.63L12 2L9.19 8.63L2 9.24L7.46 13.97L5.82 21L12 17.27Z" fill="currentColor"/>
                            </svg>
                            <%=String.format("%.1f", Double.parseDouble(movie.getRating()))%>
                        </div>
                    </div>
                    <div class="movie-info">
                        <h3><%=movie.getTitle()%></h3>
                        <div class="movie-meta">
                            <span class="movie-genre">
                                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path d="M12 2L4.5 20.29L5.21 21L12 18L18.79 21L19.5 20.29L12 2Z" fill="currentColor"/>
                                </svg>
                                <%=movie.getGenre()%>
                            </span>
                            <span class="movie-duration">
                                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path d="M11.99 2C6.47 2 2 6.48 2 12C2 17.52 6.47 22 11.99 22C17.52 22 22 17.52 22 12C22 6.48 17.52 2 11.99 2ZM12 20C7.58 20 4 16.42 4 12C4 7.58 7.58 4 12 4C16.42 4 20 7.58 20 12C20 16.42 16.42 20 12 20ZM12.5 7H11V13L16.25 16.15L17 14.92L12.5 12.25V7Z" fill="currentColor"/>
                                </svg>
                                <%=movie.getDuration()%> mins
                            </span>
                        </div>
                        <a href="${pageContext.request.contextPath}/movie-details?id=<%=movie.getId()%>" 
                           class="btn btn-outline">View Details</a>
                    </div>
                </div>
            <% 
                }
            } else { 
            %>
                <div class="no-results">
                    <svg width="100" height="100" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <path d="M18 4L20 8H17L15 4H13L15 8H12L10 4H8L10 8H7L5 4H4C2.9 4 2.01 4.9 2.01 6L2 18C2 19.1 2.9 20 4 20H20C21.1 20 22 19.1 22 18V4H18Z" fill="url(#gradient4)" opacity="0.3"/>
                        <defs>
                            <linearGradient id="gradient4" x1="2" y1="4" x2="22" y2="20">
                                <stop offset="0%" stop-color="#667eea"/>
                                <stop offset="100%" stop-color="#764ba2"/>
                            </linearGradient>
                        </defs>
                    </svg>
                    <h3>No Movies Found</h3>
                    <p>We couldn't find any movies matching your search. Try different keywords.</p>
                    <a href="${pageContext.request.contextPath}/home" class="btn btn-primary">View All Movies</a>
                </div>
            <% } %>
        </div>
    </div>
</div>

<jsp:include page="footer.jsp" />

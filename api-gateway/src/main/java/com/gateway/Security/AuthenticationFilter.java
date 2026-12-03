package com.gateway.Security; 

import com.gateway.Clients.AuthClient;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;

@Component
public class AuthenticationFilter extends OncePerRequestFilter {

    private final AuthClient authClient;

    public AuthenticationFilter(@Lazy AuthClient authClient) {
        this.authClient = authClient;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        // 1. Register aur Login ko bina token ke allow karein
        if (path.startsWith("/api/auth/register") || path.startsWith("/api/auth/login")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Header se Authorization token nikalein
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            sendError(response, 401, "Unauthorized: Please login first and provide a Bearer token.");
            return;
        }

        String token = authHeader.substring(7);

        // 3. OpenFeign se auth-user-service ke DB mein token verify karein
        Map<String, Object> user;
        try {
            user = authClient.validateToken(token);
        } catch (Exception e) {
            sendError(response, 401, "Unauthorized: Invalid or expired token.");
            return;
        }

        String role = String.valueOf(user.get("role"));

        // 4. Customer Rules: Categories/Availability dekhna aur Booking create karna
        if ((path.startsWith("/api/catalog") || path.startsWith("/api/services")) && method.equalsIgnoreCase("GET")) {
            if (!"CUSTOMER".equalsIgnoreCase(role)) {
                sendError(response, 403, "Forbidden: Only logged-in CUSTOMERS can view categories or availability.");
                return;
            }
        }

        if (path.equals("/api/bookings") && method.equalsIgnoreCase("POST")) {
            if (!"CUSTOMER".equalsIgnoreCase(role)) {
                sendError(response, 403, "Forbidden: Only logged-in CUSTOMERS can create bookings.");
                return;
            }
        }

        // 5. Provider Rules: Booking accept karna ya status change karna
        if (path.startsWith("/api/bookings/") && (method.equalsIgnoreCase("PUT") || method.equalsIgnoreCase("PATCH"))) {
            if (!"PROVIDER".equalsIgnoreCase(role)) {
                sendError(response, 403, "Forbidden: Only logged-in PROVIDERS can accept or update booking status.");
                return;
            }
        }

        // 6. Sab checks pass -> Request ko aage microservice par bhej dein
        filterChain.doFilter(request, response);
    }

    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"status\": " + status + ", \"error\": \"" + message + "\"}");
    }
}
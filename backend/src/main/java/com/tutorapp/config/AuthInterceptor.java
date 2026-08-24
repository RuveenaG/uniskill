package com.tutorapp.config;

import com.tutorapp.model.User;
import com.tutorapp.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Optional;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private UserRepository userRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // Skip auth for OPTIONS, login, register and public content
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = request.getRequestURI();
        if (path.startsWith("/api/auth/") ||
                ((path.equals("/api/listings") || path.startsWith("/api/listings/")) && "GET".equalsIgnoreCase(request.getMethod())) ||
                ((path.equals("/api/lessons") || path.startsWith("/api/lessons/")) && "GET".equalsIgnoreCase(request.getMethod())) ||
                ((path.equals("/api/sessions") || path.startsWith("/api/sessions/")) && "GET".equalsIgnoreCase(request.getMethod())) ||
                ((path.equals("/api/videos") || path.startsWith("/api/videos/")) && "GET".equalsIgnoreCase(request.getMethod())) ||
                (path.equals("/api/tutors") && "GET".equalsIgnoreCase(request.getMethod()))) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            Optional<User> user = userRepository.findByToken(token);
            if (user.isPresent()) {
                request.setAttribute("currentUser", user.get());
                return true;
            }
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return false;
    }
}

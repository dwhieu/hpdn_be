package com.example.HPDN.security;

import com.example.HPDN.models.RestaurantTable;
import com.example.HPDN.models.TableStatus;
import com.example.HPDN.repositories.RestaurantTableRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Optional;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RestaurantTableRepository tableRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        String identifier = null; // username or tablenumber
        String jwt = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
            try {
                identifier = jwtUtil.extractSubject(jwt);
            } catch (Exception e) {
                logger.warn("JWT extraction failed: " + e.getMessage());
            }
        }

        if (identifier != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            if (jwtUtil.validateToken(jwt)) {
                String role = jwtUtil.extractRole(jwt);
                
                // Additional check for Table session
                if ("TABLE".equals(role)) {
                    String sessionId = jwtUtil.extractSessionId(jwt);
                    Optional<RestaurantTable> tableOpt = tableRepository.findByTableNumber(identifier);
                    if (tableOpt.isEmpty() || 
                        tableOpt.get().getStatus() != TableStatus.ORDERING || 
                        !sessionId.equals(tableOpt.get().getCurrentSessionId())) {
                        
                        logger.warn("Invalid table session for table: " + identifier);
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid Table Session");
                        return;
                    }
                }

                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        identifier, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role)));
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        filterChain.doFilter(request, response);
    }
}

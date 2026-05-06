package com.example.Ecommerce_Self_Project.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import com.example.Ecommerce_Self_Project.service.UserService;

import java.io.IOException;

/**
 * Reads Authorization header (Bearer or raw token), validates it,
 * loads user and sets Authentication into SecurityContextHolder.
 *
 * This version contains lightweight debug logging to help diagnose 401s.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final UserService userService;
    private final JwtUtils jwtUtils;

    public JwtAuthenticationFilter(UserService userService, JwtUtils jwtUtils) {
        this.userService = userService;
        this.jwtUtils = jwtUtils;
    }

    /**
     * Accept either:
     * - "Bearer <token>" header
     * - or just "<token>" (raw token)
     */
    private String parseJwt(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null) return null;
        if (header.startsWith("Bearer ")) return header.substring(7);
        return header;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getMethod() + " " + request.getRequestURI();
        try {
            String rawHeader = request.getHeader("Authorization");
            String shortHeader = rawHeader == null ? "null" :
                    (rawHeader.length() <= 40 ? rawHeader : rawHeader.substring(0, 40) + "...");
            log.debug("[JWT-FILTER] incoming request: {} | Authorization: {}", path, shortHeader);

            String jwt = parseJwt(request);
            if (jwt == null) {
                log.debug("[JWT-FILTER] no token parsed for {}", path);
            } else {
                log.debug("[JWT-FILTER] parsed token (first40): {}", jwt.length() <= 40 ? jwt : jwt.substring(0, 40) + "...");
            }

            if (jwt != null && jwtUtils.validateToken(jwt)) {
                String username = jwtUtils.getUsernameFromToken(jwt);
                log.debug("[JWT-FILTER] token valid - username: {}", username);

                UserDetails userDetails = null;
                try {
                    userDetails = userService.loadUserByUsername(username);
                } catch (Exception e) {
                    log.warn("[JWT-FILTER] userService.loadUserByUsername threw", e);
                }

                if (userDetails == null) {
                    log.debug("[JWT-FILTER] userDetails == null for username: {}", username);
                } else {
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.debug("[JWT-FILTER] Authentication set for username: {} (authorities: {})",
                            username, userDetails.getAuthorities());
                }
            } else {
                if (jwt != null) log.debug("[JWT-FILTER] token validation failed for request {}", path);
            }

        } catch (Exception ex) {
            log.error("[JWT-FILTER] unexpected error while processing token for request {}: {}", path, ex.toString());
            // don't stop the chain
        }

        filterChain.doFilter(request, response);
    }
}

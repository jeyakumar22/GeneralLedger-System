package com.example.GeneralLedger.Config;


import com.example.GeneralLedger.Service.Security.CompanyUserDetailsService;
import com.example.GeneralLedger.Service.Security.JWTService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JWTFilter extends OncePerRequestFilter {


    private final JWTService jwtService;
    private final CompanyUserDetailsService companyUserDetailsService;


    public JWTFilter(JWTService jwtService, CompanyUserDetailsService companyUserDetailsService) {
        this.jwtService = jwtService;
        this.companyUserDetailsService = companyUserDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        System.out.println("REQUEST PATH = " + request.getRequestURI());

        String path = request.getServletPath();
        System.out.println("PATH = " + path);
        if (path.equals("/api/user/login")) {
            filterChain.doFilter(request, response);
            return;
        }
        try {
            String token = null;
            String userName = null;
            int userId = -1;
            String authHeader = request.getHeader("Authorization");

            if (authHeader != null) {
                token = authHeader.substring(7);
                userName = jwtService.extractName(token);
                userId = jwtService.extractUserId(token);
            }

            if (userName != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = companyUserDetailsService.loadUserByUsername(userName);

                if (jwtService.isTokenValid(token, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );
                    request.setAttribute("userId", userId);
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
            filterChain.doFilter(request, response);
        }catch (Exception e){
            response.setStatus(401);
            response.setContentType("application/json");

            /*String errorMessage = "Token is invalid";
            if (e.getMessage().contains("expired")) {
                errorMessage = "Token has expired. Please login again.";
            }*/
            response.getWriter().write(e.getMessage());
        }
    }
}


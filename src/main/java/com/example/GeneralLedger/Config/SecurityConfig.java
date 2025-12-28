package com.example.GeneralLedger.Config;

import com.example.GeneralLedger.Service.Security.CompanyUserDetailsService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;

@Configuration
@EnableWebSecurity

public class SecurityConfig {
    private final JWTFilter jwtFilter;

    private final CompanyUserDetailsService companyUserDetailsService;
    public SecurityConfig(JWTFilter jwtFilter, CompanyUserDetailsService companyUserDetailsService) {
        this.jwtFilter = jwtFilter;
        this.companyUserDetailsService = companyUserDetailsService;
    }


    @Bean
    public SecurityFilterChain sfc(HttpSecurity hs) throws Exception {
        hs.csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(req -> req
                        .requestMatchers( "/api/user/login/**").permitAll()
                        .requestMatchers("/api/user/register").hasAuthority("ADMIN")
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        hs .exceptionHandling(ex -> ex

                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\": \"Login Required\"}");
                })

                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\": \"Only Admin can access this endpoint\"}");
                })

        );
        hs.exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    System.out.println("AuthenticationEntryPoint triggered for path: " + request.getServletPath());
                    System.out.println("AuthException: " + authException);
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\": \"Login Required\"}");
                })
        );
        hs.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return hs.build();
    }
    @Bean
    public AuthenticationProvider authProvider(){
        DaoAuthenticationProvider provider= new DaoAuthenticationProvider(companyUserDetailsService);
        provider.setPasswordEncoder(new BCryptPasswordEncoder(12));
//        provider.setUserDetailsService(companyUserDetailsService);
        return provider;
    }

    @Bean
    public AuthenticationManager authManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}

package com.example.baicuoimodule.security.config;

import com.example.baicuoimodule.security.jwt.JwtFilter;
import com.example.baicuoimodule.security.pricipal.CustomUserDetailService;
import com.example.baicuoimodule.service.impl.TokenBlacklistService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.tomcat.util.http.Method;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {
    private final UserDetailsService userDetailsService;
    private final JwtFilter jwtFilter;
    private final TokenBlacklistService tokenBlacklistService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http){

        http.csrf(csrf -> csrf.disable())
                .sessionManagement(ss -> ss.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()
                        .requestMatchers(HttpMethod.POST,"/api/auth/verify").authenticated()
                        .requestMatchers(HttpMethod.GET,"/api/auth/me").authenticated()

                        .requestMatchers(HttpMethod.PUT,"/api/users/{userId}","/api/users/{userId}/password").authenticated()
                        .requestMatchers("/api/users/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET,"/api/courses","/api/courses/**").authenticated()
                        .requestMatchers(HttpMethod.POST,"/api/courses/{courseId}/reviews").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.POST,"/api/courses").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,"/api/courses/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE,"/api/courses/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET,"/api/lessons/**").authenticated()
                        .requestMatchers(HttpMethod.POST,"/api/lessons/**").hasAnyRole("ADMIN","TEACHER")
                        .requestMatchers(HttpMethod.PUT,"/api/lessons/**").hasAnyRole("ADMIN","TEACHER")
                        .requestMatchers(HttpMethod.DELETE,"/api/lessons/**").hasAnyRole("ADMIN","TEACHER")

                        .requestMatchers("/api/enrollments/**").hasRole("STUDENT")

                        .requestMatchers(HttpMethod.GET,"/api/notifications").authenticated()
                        .requestMatchers(HttpMethod.PUT,"/api/notifications/{notificationId}/read").authenticated()
                        .requestMatchers(HttpMethod.POST,"/api/notifications").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE,"/api/notifications/**").hasRole("ADMIN")

                        .requestMatchers("/api/reports/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PUT,"/api/reviews/**").hasAnyRole("ADMIN","STUDENT")
                        .requestMatchers(HttpMethod.DELETE,"/api/reviews/**").hasAnyRole("ADMIN","STUDENT")


                        .anyRequest().authenticated()
                )

                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessHandler((request, response, authentication) -> {
                            String authHeader = request.getHeader("Authorization");

                            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                                String token = authHeader.substring(7);

                                tokenBlacklistService.revokeToken(token);
                            }

                            response.setStatus(HttpServletResponse.SC_OK);
                        })
                )

                .authenticationProvider(authenticationProvider())

                .exceptionHandling(exp -> exp
                        .authenticationEntryPoint(new JwtAuthenticationEntryPoint())
                        .accessDeniedHandler(new JwtAccessDeniedHandler())
                )

                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(){
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(userDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }
}

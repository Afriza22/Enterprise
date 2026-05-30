package com.ticketing.booking.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth

                // 🔓 AUTH (login bebas)
                .requestMatchers("/auth/**").permitAll()

                // 🔓 PUBLIC (lihat tiket)
                .requestMatchers(HttpMethod.GET, "/tickets/**").permitAll()

                // 🔒 PROTECTED (tambah / ubah tiket)
                .requestMatchers(HttpMethod.POST, "/tickets/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/tickets/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/tickets/**").authenticated()

                // 🔒 BOOKING wajib login
                .requestMatchers("/booking/**").authenticated()

                // default
                .anyRequest().authenticated()
            )
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
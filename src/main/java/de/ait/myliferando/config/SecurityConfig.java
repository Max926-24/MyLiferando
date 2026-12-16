package de.ait.myliferando.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public FilterRegistrationBean<JwtAuthFilter> jwtFilterRegistration(JwtAuthFilter filter) {
        FilterRegistrationBean<JwtAuthFilter> filterRegistrationBean = new FilterRegistrationBean<>(filter);
        filterRegistrationBean.setEnabled(false);
        return filterRegistrationBean;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${cors.allowed-origins}") List<String> allowedOrigins) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter)
            throws Exception {
        http.csrf(csrf -> csrf.disable());

        http.authorizeHttpRequests(auth
                // /error открыта: через неё Spring отдаёт 403 и 404; если её закрыть, любой 403 превращается в 401
                -> auth.requestMatchers("/auth/**", "/error",
                        "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**")
                .permitAll()
                // каталог смотрят без входа, как в приложениях доставки
                .requestMatchers(HttpMethod.GET, "/catalog/**")
                .permitAll()
                .requestMatchers(HttpMethod.PATCH, "/orders/*/assign/*")
                .hasRole("DISPATCHER")
                .requestMatchers(HttpMethod.PATCH, "/orders/*/pick-up", "/orders/*/deliver")
                .hasRole("COURIER")
                .requestMatchers(HttpMethod.PATCH, "/orders/*/cancel")
                .hasAnyRole("CLIENT", "DISPATCHER", "CUSTOMER")
                .requestMatchers(HttpMethod.PATCH,
                        "/couriers/*/start-shift", "/couriers/*/end-shift")
                .hasRole("COURIER")
                .requestMatchers(HttpMethod.GET, "/couriers/me")
                .hasRole("COURIER")
                .requestMatchers(HttpMethod.GET, "/clients/me")
                .hasRole("CLIENT")
                .requestMatchers(HttpMethod.GET, "/couriers")
                .hasRole("DISPATCHER")
                .requestMatchers(HttpMethod.GET, "/clients")
                .hasRole("DISPATCHER")
                .requestMatchers(HttpMethod.GET, "/couriers/*")
                .hasRole("DISPATCHER")
                .requestMatchers(HttpMethod.GET, "/clients/*")
                .hasRole("DISPATCHER")
                .requestMatchers(HttpMethod.POST, "/couriers")
                .hasRole("DISPATCHER")
                .requestMatchers(HttpMethod.PUT, "/couriers/*")
                .hasRole("DISPATCHER")
                .requestMatchers(HttpMethod.DELETE, "/couriers/*")
                .hasRole("DISPATCHER")
                .requestMatchers(HttpMethod.POST, "/clients")
                .hasRole("DISPATCHER")
                .requestMatchers(HttpMethod.PUT, "/clients/*")
                .hasRole("DISPATCHER")
                .requestMatchers(HttpMethod.DELETE, "/clients/*")
                .hasRole("DISPATCHER")
                .requestMatchers(HttpMethod.POST, "/orders")
                .hasAnyRole("CLIENT", "DISPATCHER")
                .requestMatchers(HttpMethod.POST, "/orders/checkout")
                .hasRole("CUSTOMER")
                // Свои заказы видит каждый участник; что именно «своё», решает OrderService
                .requestMatchers(HttpMethod.GET, "/orders", "/orders/*")
                .hasAnyRole("CLIENT", "COURIER", "DISPATCHER", "CUSTOMER")
                .requestMatchers(HttpMethod.POST, "/users")
                .hasRole("DISPATCHER")
                .requestMatchers("/products", "/products/*")
                .hasRole("CLIENT")
                .anyRequest()
                .authenticated());
        http.sessionManagement(session
                -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        http.exceptionHandling(e -> e.authenticationEntryPoint((

                request,
                response,
                authException) -> response.sendError(401)));
        http.cors(Customizer.withDefaults());

        return http.build();
    }
}

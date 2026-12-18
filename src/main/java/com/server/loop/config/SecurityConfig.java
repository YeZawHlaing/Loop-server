package com.server.loop.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.server.loop.security.JwtAuthenticationFilter;
import com.server.loop.security.RestAccessDeniedHandler;
import com.server.loop.security.RestAuthenticationEntryPoint;

import lombok.RequiredArgsConstructor;

/**
 * Authorization model (PRD v0.0.1):
 * <ul>
 *   <li>Shopper (anonymous): public discovery - outfits, related looks, shop results, storefronts, contact.</li>
 *   <li>Member (USER): own profile, favourite hashtags, body metrics, Fit Check, closet, votes.</li>
 *   <li>Shop owner (SHOP_OWNER): additionally manages ONLY their own pages/products (checked in services).</li>
 *   <li>INFLUENCER_BLOGGER: additionally manages their own posts.</li>
 *   <li>ADMIN: curates the catalog (outfits, hashtags, places, body types) and manages users/roles.</li>
 * </ul>
 * URL rules below are the coarse gate; resource ownership is enforced in the service layer
 * through {@link com.server.loop.security.CurrentUserService}.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String ADMIN = "ADMIN";
    private static final String SHOP_OWNER = "SHOP_OWNER";
    private static final String INFLUENCER = "INFLUENCER_BLOGGER";

    /** Read-only catalog endpoints available to visitors. */
    private static final String[] PUBLIC_GET = {
            "/api/v1/trending-outfits", "/api/v1/trending-outfits/**",
            "/api/v1/pages", "/api/v1/pages/**",
            "/api/v1/posts", "/api/v1/posts/**",
            "/api/v1/products", "/api/v1/products/**",
            "/api/v1/hashtags", "/api/v1/hashtags/**",
            "/api/v1/hashtag-tiers", "/api/v1/hashtag-tiers/**",
            "/api/v1/places", "/api/v1/places/**",
            "/api/v1/body-types", "/api/v1/body-types/**",
            "/api/v1/roles"
    };

    /** Catalog resources curated by admins only (all write methods). */
    private static final String[] ADMIN_CURATED = {
            "/api/v1/trending-outfits", "/api/v1/trending-outfits/**",
            "/api/v1/hashtags", "/api/v1/hashtags/**",
            "/api/v1/hashtag-tiers", "/api/v1/hashtag-tiers/**",
            "/api/v1/places", "/api/v1/places/**",
            "/api/v1/body-types", "/api/v1/body-types/**"
    };

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;

    @Value("${app.cors.allowed-origins:http://localhost:5173}")
    private String allowedOrigins;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        // Infrastructure & docs
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                        // Auth: session-bound endpoints first, then the public ones
                        .requestMatchers("/api/v1/auth/me", "/api/v1/auth/logout-all").authenticated()
                        .requestMatchers("/api/v1/auth/**").permitAll()

                        // Public contact form (CT-01); reading messages is admin-only
                        .requestMatchers(HttpMethod.POST, "/api/v1/contact").permitAll()
                        .requestMatchers("/api/v1/contact", "/api/v1/contact/**").hasRole(ADMIN)

                        // Public discovery (EXP-01, EXP-02, SHOP-01)
                        .requestMatchers(HttpMethod.GET, PUBLIC_GET).permitAll()

                        // Administration
                        .requestMatchers("/api/v1/admin/**").hasRole(ADMIN)
                        .requestMatchers("/api/v1/users", "/api/v1/users/**").hasRole(ADMIN)
                        .requestMatchers("/api/v1/roles", "/api/v1/roles/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, ADMIN_CURATED).hasRole(ADMIN)
                        .requestMatchers(HttpMethod.PUT, ADMIN_CURATED).hasRole(ADMIN)
                        .requestMatchers(HttpMethod.PATCH, ADMIN_CURATED).hasRole(ADMIN)
                        .requestMatchers(HttpMethod.DELETE, ADMIN_CURATED).hasRole(ADMIN)
                        // Listing every user's private data is admin-only
                        .requestMatchers(HttpMethod.GET, "/api/v1/user-body-metrics", "/api/v1/closet-items").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/v1/notifications").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.PUT, "/api/v1/notifications/*").hasRole(ADMIN)

                        // Shop owners manage their own storefront (ownership enforced in services) - OWN-01
                        .requestMatchers(HttpMethod.POST, "/api/v1/pages", "/api/v1/pages/**").hasAnyRole(SHOP_OWNER, ADMIN)
                        .requestMatchers(HttpMethod.PUT, "/api/v1/pages/**").hasAnyRole(SHOP_OWNER, ADMIN)
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/pages/**").hasAnyRole(SHOP_OWNER, ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/pages/**").hasAnyRole(SHOP_OWNER, ADMIN)

                        // Influencers manage their own posts (ownership enforced in services)
                        .requestMatchers(HttpMethod.POST, "/api/v1/posts", "/api/v1/posts/**").hasAnyRole(INFLUENCER, ADMIN)
                        .requestMatchers(HttpMethod.PUT, "/api/v1/posts/**").hasAnyRole(INFLUENCER, ADMIN)
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/posts/**").hasAnyRole(INFLUENCER, ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/posts/**").hasAnyRole(INFLUENCER, ADMIN)

                        // Everything else (profile, hashtags, body metrics, Fit Check, closet, votes, notifications)
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        config.setAllowedOriginPatterns(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setExposedHeaders(List.of("WWW-Authenticate", "Retry-After"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}

package hr.span.misconfig.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * RANJIVA sigurnosna konfiguracija.
 *
 * Namjerne greske (A02):
 *  #2  Actuator (uklj. /actuator/env, /heapdump) dostupan bez prijave -> permitAll na /actuator/**.
 *  #6  Permisivni CORS (CWE-942): dopusteno BILO KOJE porijeklo (origin) "*".
 *  #7  Iskljucena sva sigurnosna HTTP zaglavlja (CWE-16): nema CSP, HSTS, X-Frame-Options...
 *  #3  Zadani racun admin/admin nije promijenjen (CWE-1392), plaintext {noop} enkoder.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // GRESKA #2: actuator (svi endpointi) bez autentikacije
                        .requestMatchers("/actuator/**", "/h2-console/**").permitAll()
                        .requestMatchers("/login", "/css/**").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form.loginPage("/login").permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login"))
                // GRESKA #6: permisivni CORS
                .cors(cors -> cors.configurationSource(permissiveCors()))
                // GRESKA #7: gasimo sva sigurnosna zaglavlja i CSRF
                .csrf(csrf -> csrf.disable())
                .headers(headers -> headers.disable());
        return http.build();
    }

    private CorsConfigurationSource permissiveCors() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("*"));          // bilo koje porijeklo
        config.setAllowedMethods(List.of("*"));
        config.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    InMemoryUserDetailsManager userDetailsService() {
        // GRESKA #3: zadani racun "admin/admin" - nikad promijenjen
        UserDetails admin = User.withUsername("admin").password("{noop}admin").roles("ADMIN").build();
        UserDetails user = User.withUsername("korisnik").password("{noop}korisnik123").roles("USER").build();
        return new InMemoryUserDetailsManager(admin, user);
    }
}

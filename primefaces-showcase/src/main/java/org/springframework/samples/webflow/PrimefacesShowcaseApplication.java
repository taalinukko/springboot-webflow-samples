package org.springframework.samples.webflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@SpringBootApplication
public class PrimefacesShowcaseApplication {
    public static void main(String[] args) {
        SpringApplication.run(PrimefacesShowcaseApplication.class, args);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Authorize requests: open static/resources and public pages; secure the rest
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/", "/index", "/error",
                                // PrimeFaces/JSF resources
                                "/javax.faces.resource/**",
                                // Static resources (if used)
                                "/resources/**", "/webjars/**", "/css/**", "/js/**", "/images/**"
                        ).permitAll()
                        .anyRequest().permitAll()//.authenticated()
                )
                // Use Spring Security’s default login page (generated automatically)
                .formLogin(form -> form.permitAll())
                // Allow everyone to hit logout endpoint
                .logout(logout -> logout.permitAll());

        // Keep CSRF enabled for JSF/PrimeFaces. If you add REST APIs:
        // .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"));

        return http.build();
    }

    // Demo user store. Replace with a persistent store (JPA/LDAP) for production.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService users(PasswordEncoder encoder) {
        UserDetails user = User.withUsername("weblogic")
                .password(encoder.encode("we1come"))
                .roles("USER")
                .build();

        // Add more users/roles as needed
        return new InMemoryUserDetailsManager(user);
    }

}

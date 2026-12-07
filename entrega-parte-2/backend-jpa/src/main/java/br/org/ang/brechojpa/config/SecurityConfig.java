package br.org.ang.brechojpa.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    UserDetailsService users(PasswordEncoder encoder,
            @Value("${app.admin.username}") String username,
            @Value("${app.admin.password}") String password) {
        return new InMemoryUserDetailsManager(User.withUsername(username)
                .password(encoder.encode(password)).roles("ADMINISTRADOR").build());
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        var console = new AntPathRequestMatcher("/h2-console/**");
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(new AntPathRequestMatcher("/"),
                        new AntPathRequestMatcher("/index.html"),
                        new AntPathRequestMatcher("/app.js"),
                        new AntPathRequestMatcher("/style.css"),
                        new AntPathRequestMatcher("/favicon.ico"),
                        new AntPathRequestMatcher("/health"),
                        new AntPathRequestMatcher("/api/auth/csrf", "GET"),
                        new AntPathRequestMatcher("/api/auth/login", "POST"),
                        new AntPathRequestMatcher("/error")).permitAll()
                .requestMatchers(console).hasRole("ADMINISTRADOR")
                .anyRequest().hasRole("ADMINISTRADOR"))
            .csrf(csrf -> csrf.ignoringRequestMatchers(console))
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
            .requestCache(cache -> cache.disable())
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint((req,res,e) -> res.setStatus(401)))
            .formLogin(form -> form.loginPage("/")
                .loginProcessingUrl("/api/auth/login")
                .successHandler((req,res,auth) -> res.setStatus(204))
                .failureHandler((req,res,e) -> res.setStatus(401)))
            .logout(logout -> logout.logoutRequestMatcher(new AntPathRequestMatcher("/api/auth/logout", "POST"))
                .invalidateHttpSession(true).clearAuthentication(true).deleteCookies("JSESSIONID")
                .logoutSuccessHandler((req,res,auth) -> res.setStatus(204)));
        return http.build();
    }
}

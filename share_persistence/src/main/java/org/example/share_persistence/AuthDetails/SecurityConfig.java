package org.example.share_persistence.AuthDetails;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {


    private  final CustomUserDetailsService userDetailsService;
    private  final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomAuthExceptionHandler customAuthenticationEntryPoint;



    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }


    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .exceptionHandling(ex ->ex
                                .authenticationEntryPoint(customAuthenticationEntryPoint)
                        .authenticationEntryPoint(customAuthenticationEntryPoint))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()

////                        user
//                        .requestMatchers("/api/users/save").hasRole("ADMIN")
//                        .requestMatchers("/api/users/{id}").hasRole("ADMIN")
//                        .requestMatchers("/api/users/get").hasAnyRole("ADMIN", "USER")
//                        .requestMatchers("/api/users/filter").hasAnyRole("ADMIN", "USER")
//                        .requestMatchers("/api/users/update").hasRole( "USER")
//
////                        skill
//                                .requestMatchers("/users/{userId}/skills/**").hasRole("USER")
////                         post
//                                .requestMatchers("/api/posts/**").hasAnyRole("USER","ADMIN")
////                      notification
//                                .requestMatchers("/api/notifications/{userId}").hasRole("USER")
//                                .requestMatchers("/api/notifications").hasRole("USER")
//                                .requestMatchers("/api/notifications/**").hasRole("ADMIN")
////                          message
//                                .requestMatchers("/messages").hasRole("USER")
//                                .requestMatchers("/messages/received/**").hasRole("USER")
//                                .requestMatchers("/messages/**").hasRole("ADMIN")
//
////                          like
//                                .requestMatchers("/api/likes/post/{postId}").hasRole("USER")
//                                .requestMatchers("/api/likes/post/{postId}/likes").hasAnyRole("USER", "ADMIN")
//                                .requestMatchers("/api/likes/{likeId}").hasAnyRole("USER", "ADMIN")
//                                .requestMatchers("/api/likes/{likeId}/delete").hasAnyRole("USER","ADMIN")
//                                .requestMatchers("/api/likes/{likeId}").hasAnyRole("USER","ADMIN")
////                        job
//                                .requestMatchers("/api/job").hasAnyRole("ADMIN","USER")
////                          jobapllication
//                                .requestMatchers("/api/jobapplications").hasRole("USER")
//                                .requestMatchers("/api/jobapplications/{jobId}").hasAnyRole("ADMIN","USER")
//                                .requestMatchers("/api/jobapplications/{jobId}/delete").hasAnyRole("ADMIN","USER")
//                                .requestMatchers("/api/jobapplications/user/{userId}").hasAnyRole("ADMIN","USER")
//                                .requestMatchers("/api/jobapplications/{applicationId}/status").hasRole("USER")
//
////                        Excperience
//                                .requestMatchers("/experience/**").hasAnyRole("ADMIN","USER")
//
////                          Education
//                                .requestMatchers("/users/{userId}/educations").hasRole("USER")
//                                .requestMatchers("/users/{userId}/educations/user").hasAnyRole("ADMIN","USER")
//                                .requestMatchers("/users/{userId}/educations/{educationId}").hasRole("USER")
//
////                        connection
//                                .requestMatchers("/connections/request").hasRole("USER")
//                                .requestMatchers("/connections/reject/{connectionId}").hasRole("USER")
//                                .requestMatchers("/connections/accept/{connectionId}").hasAnyRole("USER","ADMIN")
//                                .requestMatchers("/connections/user/{userId}").hasRole("ADMIN")
//                                .requestMatchers("/connections/{connectionId}").hasRole("ADMIN")
//
////                        comments
//                                .requestMatchers("/comments/{postId}").hasRole("USER")
//                                .requestMatchers("/comments/post/{postId}").hasAnyRole("ADMIN","USER")
//                                .requestMatchers("/comments/{commentId}").hasAnyRole("ADMIN","USER")
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

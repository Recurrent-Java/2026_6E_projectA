package com.recurrent.projectA.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

@Configuration
@EnableWebSecurity
public class ProjectASecurityConfig {

//	 一時的にコメントアウト
//   多画面を確認したいため
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(
//            HttpSecurity http) throws Exception {
//
//        http
//            .authorizeHttpRequests(auth -> auth
//
//                .requestMatchers(
//                    "/css/**",
//                    "/images/**",
//                    "/js/**",
//                    "/admin/login",
//                    "/login",
//                    "/error",
//                    "/home"
//                ).permitAll()
//
//                .requestMatchers("/admin/**")
//                    .hasRole("ADMIN")
//
//                .anyRequest().authenticated()
//            )
//
//            .formLogin(form -> form
//                .loginPage("/admin/login")
//                .loginProcessingUrl("/login")
//                .usernameParameter("email")
//                .passwordParameter("password")
//
//                .successHandler((request, response, authentication) -> {
//
//                    boolean isAdmin = authentication.getAuthorities()
//                        .stream()
//                        .anyMatch(authority ->
//                            authority.getAuthority().equals("ROLE_ADMIN"));
//
//                    if (isAdmin) {
//                        response.sendRedirect(
//                            request.getContextPath() + "/admin/home");
//                    } else {
//                        response.sendRedirect(
//                            request.getContextPath() + "/");
//                    }
//                })
//
//                .failureUrl("/admin/login?error")
//                .permitAll()
//            )
//
//            .logout(logout -> logout
//                .logoutUrl("/logout")
//                .logoutSuccessUrl("/admin/login?logout")
//                .invalidateHttpSession(true)
//                .deleteCookies("JSESSIONID")
//                .permitAll()
//            );
//
//        return http.build();
//    }
}
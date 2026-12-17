//package com.recurrent.projectA.security;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//
//@Configuration
//@EnableWebSecurity
//public class ProjectASecurityConfig {
//
//	@Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//	
//    @Bean
//    public SecurityFilterChain securityFilterChain(
//            HttpSecurity http) throws Exception {
//
////        いったんコメントアウト
////        パスワードの入力制限と未ログインの制限を解除したいため
////        http
////            .authorizeHttpRequests(auth -> auth
////
////                .requestMatchers(
////                    "/css/**",
////                    "/images/**",
////                    "/js/**",
////                    "/admin/login",
////                    "/login",
////                    "/error",
////                    "/home"
////                ).permitAll()
////
////                .requestMatchers("/admin/**")
////                    .hasRole("ADMIN")
////
////                .anyRequest().authenticated()
////            )
////
////            .formLogin(form -> form
////                .loginPage("/admin/login")
////                .loginProcessingUrl("/login")
////                .usernameParameter("email")
////                .passwordParameter("password")
////
////                .successHandler((request, response, authentication) -> {
////
////                    boolean isAdmin = authentication.getAuthorities()
////                        .stream()
////                        .anyMatch(authority ->
////                            authority.getAuthority().equals("ROLE_ADMIN"));
////
////                    if (isAdmin) {
////                        response.sendRedirect(
////                            request.getContextPath() + "/admin/home");
////                    } else {
////                        response.sendRedirect(
////                            request.getContextPath() + "/");
////                    }
////                })
////
////                .failureUrl("/admin/login?error")
////                .permitAll()
////            )
////
////            .logout(logout -> logout
////                .logoutUrl("/logout")
////                .logoutSuccessUrl("/admin/login?logout")
////                .invalidateHttpSession(true)
////                .deleteCookies("JSESSIONID")
////                .permitAll()
////            );
//
//        return http.build();
//    }
//}
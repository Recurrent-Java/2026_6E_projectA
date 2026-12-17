package com.recurrent.projectA.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class AdminPasswordGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        String password = "Admin1234";

        String hash = "$2a$10$M7UlQTCi5F5cbfd1RKQlXOL.DAliJEYF9MW/4xVuCdZR.JZLDRbFm";

        System.out.println(encoder.matches(password, hash));
    }
}
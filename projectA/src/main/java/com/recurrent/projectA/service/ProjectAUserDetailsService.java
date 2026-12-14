package com.recurrent.projectA.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.recurrent.projectA.entity.AdminAccount;
import com.recurrent.projectA.entity.User;
import com.recurrent.projectA.repository.AdminAccountRepository;
import com.recurrent.projectA.repository.UserRepository;

@Service
public class ProjectAUserDetailsService implements UserDetailsService {

    private final AdminAccountRepository adminAccountRepository;
    private final UserRepository userRepository;

    public ProjectAUserDetailsService(
            AdminAccountRepository adminAccountRepository,
            UserRepository userRepository) {

        this.adminAccountRepository = adminAccountRepository;
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        AdminAccount admin = adminAccountRepository
                .findByEmail(email).orElse(null);

        User user = userRepository
                .findByEmail(email).orElse(null);

        if (admin != null && user != null) {
            throw new UsernameNotFoundException(
                    "メールアドレスが重複しています");
        }

        if (admin != null) {

            return org.springframework.security.core.userdetails.User
                    .withUsername(admin.getEmail())
                    .password(admin.getPassword())
                    .roles("ADMIN")
                    .build();
        }

        if (user != null) {

            return org.springframework.security.core.userdetails.User
                    .withUsername(user.getEmail())
                    .password(user.getPassword())
                    .roles("USER")
                    .build();
        }

        throw new UsernameNotFoundException(
                "アカウントが見つかりません");
    }
}
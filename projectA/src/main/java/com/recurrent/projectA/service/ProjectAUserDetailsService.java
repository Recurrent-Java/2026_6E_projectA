package com.recurrent.projectA.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.recurrent.projectA.entity.Administrator;
import com.recurrent.projectA.entity.User;
import com.recurrent.projectA.repository.AdministratorRepository;
import com.recurrent.projectA.repository.UserRepository;

//ログイン・会員登録時の認証関連処理
@Service
public class ProjectAUserDetailsService implements UserDetailsService {

        private final AdministratorRepository administratorRepository;
        private final UserRepository userRepository;

        public ProjectAUserDetailsService(
                        AdministratorRepository administratorRepository,
                        UserRepository userRepository) {

                this.administratorRepository = administratorRepository;
                this.userRepository = userRepository;
        }

        @Override
        public UserDetails loadUserByUsername(String email)
                        throws UsernameNotFoundException {

                Administrator admin = administratorRepository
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
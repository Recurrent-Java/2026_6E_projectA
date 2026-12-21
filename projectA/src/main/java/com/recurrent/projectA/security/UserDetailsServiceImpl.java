package com.recurrent.projectA.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.recurrent.projectA.entity.User;
import com.recurrent.projectA.repository.UserRepository;

/**
 * ユーザー認証サービス
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    // ユーザーRepository
    private final UserRepository userRepository;

    /**
     * コンストラクタインジェクション
     * @param userRepository
     */
    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 入力されたメールアドレスと一致する退会していないユーザー情報を取得
     * @param email
     * @return UserDetails
     * @throws UsernameNotFoundException
     */
    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        // 入力されたメールアドレスから退会していないユーザー情報を取得
    	User user = userRepository
    	        .findByEmailAndIsDeletedFalse(email)
    	        .orElse(null);

        // ユーザーが存在しない、または退会済みの場合
        if (user == null) {
            throw new UsernameNotFoundException(
                    "ユーザーが見つかりませんでした。"
            );
        }

        // UserDetailsオブジェクトの生成
        UserDetails userDetails = new UserDetailsImpl(user);

        return userDetails;
    }
}
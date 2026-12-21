package com.recurrent.projectA.security;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import com.recurrent.projectA.repository.UserRepository;

/**
 * ログイン中のユーザーの退会状態を確認するフィルター
 */
public class UserStatusFilter extends OncePerRequestFilter {

    // ユーザーRepository
    private final UserRepository userRepository;

    /**
     * コンストラクタ
     * @param userRepository
     */
    public UserStatusFilter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 静的ファイルへのアクセスは退会状態の確認対象外とする
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getServletPath();

        return path.startsWith("/css/")
                || path.startsWith("/images/")
                || path.startsWith("/js/");
    }

    /**
     * ログイン中のユーザーが退会していないか確認する
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // 現在の認証情報を取得
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // ユーザーとしてログインしている場合
        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal()
                        instanceof UserDetailsImpl userDetails) {

            // ログイン中のユーザーIDを取得
            Integer userId = userDetails.getUserId();

            // 退会していないユーザーが存在するか確認
            boolean isActive = userRepository
                    .findByUserIdAndIsDeletedFalse(userId)
                    .isPresent();

            // 退会済み、またはユーザーが存在しない場合
            if (!isActive) {

                // ログアウト処理とセッションの無効化
                new SecurityContextLogoutHandler()
                        .logout(request, response, authentication);

                // ログイン画面にリダイレクト
                response.sendRedirect(
                        request.getContextPath() + "/login?withdrawn");

                return;
            }
        }

        // 通常の処理を継続
        filterChain.doFilter(request, response);
    }
}
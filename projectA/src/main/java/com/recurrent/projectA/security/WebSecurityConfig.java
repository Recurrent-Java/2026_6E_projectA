package com.recurrent.projectA.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.recurrent.projectA.repository.UserRepository;
import com.recurrent.projectA.security.admin.AdminDetailsServiceImpl;

/**
 * Spring Security設定
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {

	// ユーザー認証サービス
	private final UserDetailsServiceImpl userDetailsService;

	// 管理者認証サービス
	private final AdminDetailsServiceImpl adminDetailsService;

	// ユーザーRepository
	private final UserRepository userRepository;

	/**
	 * コンストラクタインジェクション
	 * @param userDetailsService
	 * @param adminDetailsService
	 * @param userRepository
	 */
	public WebSecurityConfig(
			UserDetailsServiceImpl userDetailsService,
			AdminDetailsServiceImpl adminDetailsService,
			UserRepository userRepository) {

		this.userDetailsService = userDetailsService;
		this.adminDetailsService = adminDetailsService;
		this.userRepository = userRepository;
	}

	/**
	 * 管理者側のセキュリティ設定
	 * @param http
	 * @return SecurityFilterChain
	 * @throws Exception
	 */
	@Bean
	@Order(1)
	SecurityFilterChain adminSecurityFilterChain(HttpSecurity http)
			throws Exception {

		// 管理者側の認証処理を設定
		DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(adminDetailsService);

		// パスワードの照合方法を設定
		authenticationProvider.setPasswordEncoder(passwordEncoder());

		http
				// 管理者側のURLを対象とする
				.securityMatcher("/admin/**")

				// 管理者専用の認証処理を設定
				.authenticationManager(
						new ProviderManager(authenticationProvider))

				// アクセス許可に関する設定
				.authorizeHttpRequests(
						(requests) -> requests

								// // ログイン画面は全員アクセス可能
								// .requestMatchers(
								// 		"/admin/login"
								// ).permitAll()

								// // 上記以外は管理者のみアクセス可能
								// .anyRequest().access(
								// 		(authentication, context) ->
								// 				new AuthorizationDecision(
								// 						authentication.get().isAuthenticated()
								// 						&& authentication.get().getPrincipal()
								// 								instanceof AdminDetailsImpl
								// 				)
								// )

								// 開発中のみすべてのアクセスを許可（ローカル・テストデータ限定）
								.anyRequest().permitAll())

				// ログインに関する設定
				.formLogin((form) -> form
						// ログイン画面のURL（GET）
						.loginPage("/admin/login")
						// ログインフォームの送信先URL（POST）
						.loginProcessingUrl("/admin/login")
						// ログイン成功時のリダイレクト先URL
						.defaultSuccessUrl("/admin/home", true)
						// ログイン失敗時の処理
						.failureHandler((request, response, exception) -> {

							// 入力されたメールアドレスを取得
							String email = request.getParameter("email");

							// メールアドレスをセッションに一時保存
							request.getSession().setAttribute(
									"adminLoginEmail",
									email);

							// ログイン画面へリダイレクト
							response.sendRedirect(
									request.getContextPath() + "/admin/login?error");
						})
						// メールアドレスのname属性
						.usernameParameter("email")
						// パスワードのname属性
						.passwordParameter("password")
						// ログイン関連のURLへのアクセスを許可
						.permitAll())

				// ログアウトに関する設定
				.logout((logout) -> logout
						// ログアウト処理のURL
						.logoutUrl("/admin/logout")
						// ログアウト成功時のリダイレクト先URL
						.logoutSuccessUrl("/admin/login?loggedOut")
						// ログアウト関連のURLへのアクセスを許可
						.permitAll());

		return http.build();
	}

	/**
	 * ユーザー側のセキュリティ設定
	 * @param http
	 * @return SecurityFilterChain
	 * @throws Exception
	 */
	@Bean
	@Order(2)
	SecurityFilterChain userSecurityFilterChain(HttpSecurity http)
			throws Exception {

		// ユーザー側の認証処理を設定
		DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(userDetailsService);

		// パスワードの照合方法を設定
		authenticationProvider.setPasswordEncoder(passwordEncoder());

		http
				// ユーザー専用の認証処理を設定
				.authenticationManager(
						new ProviderManager(authenticationProvider))

				// ログイン中のユーザーの退会状態を確認
				.addFilterBefore(
						new UserStatusFilter(userRepository),
						UsernamePasswordAuthenticationFilter.class)

				// アクセス許可に関する設定
				.authorizeHttpRequests(
						(requests) -> requests

								// // 静的ファイルへのアクセスを許可
								// .requestMatchers(
								// 		"/css/**",
								// 		"/images/**",
								// 		"/js/**"
								// ).permitAll()

								// // 未ログインでもアクセス可能なURL
								// .requestMatchers(
								// 		"/",
								// 		"/home",
								// 		"/login",
								// 		"/userRegister",
								// 		"/error",
								// 		"/products",
								// 		"/aboutAllergy",
								// 		"/guide",
								// 		"/contact",
								// 		"/notation"
								// ).permitAll()

								// // 上記以外はユーザーのみアクセス可能
								// .anyRequest().access(
								// 		(authentication, context) ->
								// 				new AuthorizationDecision(
								// 						authentication.get().isAuthenticated()
								// 						&& authentication.get().getPrincipal()
								// 								instanceof UserDetailsImpl
								// 				)
								// )

								// 開発中のみすべてのアクセスを許可（ローカル・テストデータ限定）
								.anyRequest().permitAll())

				// ログインに関する設定
				.formLogin((form) -> form
						// ログイン画面のURL（GET）
						.loginPage("/login")
						// ログインフォームの送信先URL（POST）
						.loginProcessingUrl("/login")
						// ログイン成功時のリダイレクト先URL
						.defaultSuccessUrl("/home", true)
						// ログイン失敗時のリダイレクト先URL
						.failureUrl("/login?error")
						// メールアドレスのname属性
						.usernameParameter("email")
						// パスワードのname属性
						.passwordParameter("password")
						// ログイン関連のURLへのアクセスを許可
						.permitAll())

				// ログアウトに関する設定
				.logout((logout) -> logout
						// ログアウト処理のURL
						.logoutUrl("/logout")
						// ログアウト成功時のリダイレクト先URL
						.logoutSuccessUrl("/login?loggedOut")
						// ログアウト関連のURLへのアクセスを許可
						.permitAll());

		return http.build();
	}

	/**
	 * パスワードのハッシュ化設定
	 * @return PasswordEncoder
	 */
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
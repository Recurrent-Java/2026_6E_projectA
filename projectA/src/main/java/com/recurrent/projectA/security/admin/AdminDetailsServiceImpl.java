package com.recurrent.projectA.security.admin;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.recurrent.projectA.entity.Administrator;
import com.recurrent.projectA.repository.AdministratorRepository;

/**
 * 管理者認証サービス
 */
@Service
public class AdminDetailsServiceImpl implements UserDetailsService {

	// 管理者Repository
	private final AdministratorRepository administratorRepository;

	/**
	 * コンストラクタインジェクション
	 * @param administratorRepository
	 */
	public AdminDetailsServiceImpl(
			AdministratorRepository administratorRepository
	) {
		this.administratorRepository = administratorRepository;
	}

	/**
	 * 入力されたメールアドレスと一致する管理者情報を取得
	 * @param email
	 * @return UserDetails
	 * @throws UsernameNotFoundException
	 */
	@Override
	public UserDetails loadUserByUsername(String email)
			throws UsernameNotFoundException {

		// 入力されたメールアドレスから管理者情報を取得
		Administrator administrator =
				administratorRepository.findByEmail(email).orElse(null);

		// 管理者が存在しない場合
		if (administrator == null) {
			throw new UsernameNotFoundException(
					"管理者が見つかりませんでした。"
			);
		}

		// UserDetailsオブジェクトの生成
		UserDetails userDetails =
				new AdminDetailsImpl(administrator);

		return userDetails;
	}
}
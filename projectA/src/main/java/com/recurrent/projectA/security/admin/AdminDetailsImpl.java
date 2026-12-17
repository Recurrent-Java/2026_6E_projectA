package com.recurrent.projectA.security.admin;

import java.util.Collection;
import java.util.Collections;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.recurrent.projectA.entity.Administrator;

/**
 * 管理者認証情報管理
 */
public class AdminDetailsImpl implements UserDetails {

	// 管理者情報の管理用フィールド
	private final Administrator administrator;

	/**
	 * コンストラクタ
	 * @param administrator
	 */
	public AdminDetailsImpl(Administrator administrator) {
		this.administrator = administrator;
	}

	/**
	 * 権限情報を返却
	 * 今回は権限による管理を行わないため、空のリストを返却する
	 * @return Collection<? extends GrantedAuthority>
	 */
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return Collections.emptyList();
	}

	/**
	 * ハッシュ化済みのパスワードを返却
	 * @return String
	 */
	@Override
	public @Nullable String getPassword() {
		return this.administrator.getPassword();
	}

	/**
	 * ログイン時に設定したメールアドレスを返却
	 * @return String
	 */
	@Override
	public String getUsername() {
		return this.administrator.getEmail();
	}

	/*
	 * アカウントの有効期限、ロック、有効・無効の管理は
	 * 今回実装しないため、必ずtrueを返却する
	 */

	/**
	 * アカウントが期限切れでなければtrueを返す
	 * @return boolean
	 */
	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	/**
	 * 管理者がロックされていなければtrueを返す
	 * @return boolean
	 */
	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	/**
	 * パスワードが有効期限内であればtrueを返す
	 * @return boolean
	 */
	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	/**
	 * 管理者が有効化されていればtrueを返す
	 * @return boolean
	 */
	@Override
	public boolean isEnabled() {
		return true;
	}

	/**
	 * 管理者IDを取得
	 * @return Integer
	 */
	public Integer getAdministratorId() {
		return this.administrator.getAdministratorId();
	}

	/**
	 * 管理者名を取得
	 * @return String
	 */
	public String getName() {
		return this.administrator.getAdministratorName();
	}
}
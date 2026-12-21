package com.recurrent.projectA.security;

import java.util.Collection;
import java.util.Collections;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.recurrent.projectA.entity.User;

/**
 * ユーザー認証情報管理
 */
public class UserDetailsImpl implements UserDetails {

	// ユーザー情報の管理用フィールド
	private final User user;

	/**
	 * コンストラクタ
	 * @param user
	 */
	public UserDetailsImpl(User user) {
		this.user = user;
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
		return this.user.getPassword();
	}

	/**
	 * ログイン時に設定したメールアドレスを返却
	 * @return String
	 */
	@Override
	public String getUsername() {
		return this.user.getEmail();
	}

	/*
	 * アカウントの有効期限、ロック、パスワードの有効期限は
	 * 管理しないため、必ずtrueを返却する。
	 * アカウントの有効・無効は削除フラグで管理する。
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
	 * ユーザーがロックされていなければtrueを返す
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
	 * ユーザーが退会していなければtrueを返す
	 * @return boolean
	 */
	@Override
	public boolean isEnabled() {
	    return Boolean.FALSE.equals(this.user.getIsDeleted());
	}

	/**
	 * ユーザーIDを取得
	 * @return Integer
	 */
	public Integer getUserId() {
		return this.user.getUserId();
	}

	/**
	 * ユーザー名を取得
	 * @return String
	 */
	public String getName() {
		return this.user.getUserName();
	}

	/**
	 * 郵便番号を取得
	 * @return String
	 */
	public String getPostalCode() {
		return this.user.getPostalCode();
	}

	/**
	 * 都道府県を取得
	 * @return String
	 */
	public String getPrefecture() {
		return this.user.getPrefecture();
	}

	/**
	 * 市町村を取得
	 * @return String
	 */
	public String getCity() {
		return this.user.getCity();
	}

	/**
	 * 番地・建物名・部屋番号を取得
	 * @return String
	 */
	public String getAddressLine() {
		return this.user.getAddressLine();
	}

	/**
	 * 住所を取得
	 * @return String
	 */
	public String getAddress() {
		return this.user.getPrefecture()
				+ this.user.getCity()
				+ this.user.getAddressLine();
	}

	/**
	 * 電話番号を取得
	 * @return String
	 */
	public String getPhone() {
		return this.user.getPhone();
	}
	

    /**
     * ログイン中のユーザー情報を更新する。
     *
     * @param updatedUser 更新後のユーザー情報
     */
    public void updateUser(User updatedUser) {
        this.user.setUserName(updatedUser.getUserName());
        this.user.setEmail(updatedUser.getEmail());
        this.user.setPostalCode(updatedUser.getPostalCode());
        this.user.setPrefecture(updatedUser.getPrefecture());
        this.user.setCity(updatedUser.getCity());
        this.user.setAddressLine(updatedUser.getAddressLine());
        this.user.setPhone(updatedUser.getPhone());
    }

}
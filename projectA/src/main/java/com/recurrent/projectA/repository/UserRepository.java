package com.recurrent.projectA.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectA.entity.User;

public interface UserRepository extends JpaRepository<User, Integer> {

	// 指定されたメールアドレスのユーザーが存在するか確認する（退会済みを含む）
	boolean existsByEmail(String email);
	
	// ユーザーを全件取得する（削除済みを含む）
	List<User> findAll();

	// 削除されていないユーザーを全件取得する
	List<User> findAllByIsDeletedFalse();

	// 指定されたユーザーIDのユーザーを取得する（削除済みを含む）
	Optional<User> findById(Integer userId);

	// 指定されたユーザーIDの削除されていないユーザーを取得する
	Optional<User> findByUserIdAndIsDeletedFalse(
	        Integer userId);
	
	// 指定されたメールアドレスのユーザーを取得する（退会済みを含む）
	Optional<User> findByEmail(String email);

	// 指定されたメールアドレスの退会していないユーザーを取得する
	Optional<User> findByEmailAndIsDeletedFalse(String email);
	
	// 指定されたメールアドレスが、指定ユーザー以外に使用されているか確認する
	boolean existsByEmailAndUserIdNot(String email, Integer userId);
	/**
     * ユーザーを論理削除する。
     *
     * @param userId ユーザーID
     * @return 更新件数
     */
    @Transactional
    @Modifying
    @Query("""
        UPDATE User u
        SET u.isDeleted = true,
            u.deletedAt = CURRENT_TIMESTAMP
        WHERE u.userId = :userId
          AND u.isDeleted = false
        """)
    int logicalDeleteById(
        @Param("userId") Integer userId
    );

}
package com.recurrent.projectA.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectA.entity.Soup;

public interface SoupRepository
		extends JpaRepository<Soup, Integer> {

	// スープを全件取得する（削除済みを含む）
	List<Soup> findAll();

	// 削除されていないスープを全件取得する
	List<Soup> findAllByIsDeletedFalse();

	// 指定されたスープIDのスープを取得する（削除済みを含む）
	Optional<Soup> findById(Integer soupId);

	// 指定されたスープIDの削除されていないスープを取得する
	Optional<Soup> findBySoupIdAndIsDeletedFalse(
			Integer soupId);

	/**
	 * スープを論理削除する。
	 *
	 * @param soupId スープID
	 * @return 更新件数
	 */
	@Transactional
	@Modifying
	@Query("""
			UPDATE Soup s
			SET s.isDeleted = true,
			    s.deletedAt = CURRENT_TIMESTAMP
			WHERE s.soupId = :soupId
			  AND s.isDeleted = false
			""")
	int logicalDeleteById(@Param("soupId") Integer soupId);

	/**
	 * スープの論理削除を解除する。
	 *
	 * @param soupId スープID
	 * @return 更新件数
	 */
	@Transactional
	@Modifying
	@Query("""
			UPDATE Soup s
			SET s.isDeleted = false,
			    s.deletedAt = NULL
			WHERE s.soupId = :soupId
			  AND s.isDeleted = true
			""")
	int restoreById(@Param("soupId") Integer soupId);

	// 指定されたスープIDのスープをロックして取得する
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			SELECT s
			FROM Soup s
			WHERE s.soupId = :soupId
			""")
	Optional<Soup> findByIdForUpdate(
			@Param("soupId") Integer soupId);
}
package com.example.session10_ex02.repository;

import com.example.session10_ex02.model.entity.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface IUserAccountRepository extends JpaRepository<UserAccount, Long> {
    @Query("SELECT ua FROM UserAccount ua WHERE ua.user.id = :userId")
    Optional<UserAccount> findByUserId(@Param("userId") Long userId);
}

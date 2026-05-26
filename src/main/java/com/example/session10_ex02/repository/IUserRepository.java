package com.example.session10_ex02.repository;

import com.example.session10_ex02.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IUserRepository extends JpaRepository<User, Long> {
}

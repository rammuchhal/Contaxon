package com.app.sch.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.app.sch.entities.User;

public interface UserRepo extends JpaRepository<User, String> {
    Optional<User> findByEmail(String email);

    Optional<User> findByEmailToken(String token);
}

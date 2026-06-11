package com.example.web.userConfiguration;

import com.example.web.userConfiguration.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface UserRepo extends JpaRepository<User, Long> {

    @Query("SELECT u FROM User u WHERE u.username = ?1")
    User findByUsername(String username);
    @Transactional
    @Modifying
    @Query("UPDATE User u SET u.enabled = TRUE WHERE u.username = ?1")
    int enableUser(String email);

    @Query("SELECT u.enabled FROM User u WHERE u.username = ?1")
    Boolean findEnableByUsername(String username);
}

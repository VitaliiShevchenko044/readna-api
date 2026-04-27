package com.readna.user.repository;

import com.readna.common.security.provider.AuthProvider;
import com.readna.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("SELECT u.id FROM User u WHERE u.email = :email")
    Optional<Long> getIdByEmail(String email);

    @Query("SELECT u.provider FROM User u WHERE u.email = :email")
    Optional<AuthProvider> getProviderByEmail(String email);
}

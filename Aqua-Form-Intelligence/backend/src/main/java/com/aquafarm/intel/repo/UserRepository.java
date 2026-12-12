package com.aquafarm.intel.repo;
import com.aquafarm.intel.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface UserRepository extends JpaRepository<User, UUID> {
    java.util.Optional<User> findByUsername(String username); boolean existsByUsername(String username);
}

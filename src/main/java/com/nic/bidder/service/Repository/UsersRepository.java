package com.nic.bidder.service.Repository;

import com.nic.bidder.service.Entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsersRepository extends JpaRepository<Users, Long> {

    Optional<Users> findByUsername(String username);
    Optional<Users> findByIdAndUserId(Long userId, String uuid);
    Users findByEmailAddress(String emailAddress);
    boolean existsByUsername(String username);
    boolean existsByEmailAddress(String emailAddress);
    boolean existsByContactNumber(String contactNumber);
    Optional<Users> findByContactNumber(String contactNumber);
}

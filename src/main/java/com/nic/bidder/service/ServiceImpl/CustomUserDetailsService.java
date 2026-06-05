package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.Entity.Users;
import com.nic.bidder.service.Repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Slf4j
@NullMarked
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsersRepository usersRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        try {
            Users userCredential = usersRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

            boolean enabled = Boolean.TRUE.equals(userCredential.getIsActive());
            return new User(
                    userCredential.getUsername(),
                    userCredential.getPasswordHash(),
                    enabled,
                    true,
                    true,
                    true,
                    new ArrayList<>()
            );
        } catch (UsernameNotFoundException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Failed to load user details for username: {}", username, ex);
            throw new UsernameNotFoundException("Unable to load user: " + username, ex);
        }
    }
}

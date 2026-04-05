package com.zorvyn.finance.security;

import com.zorvyn.finance.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DatabaseUserDetailsService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userAccountRepository
                .findByUsername(username)
                .map(u -> new AuthUser(
                        u.getId(),
                        u.getUsername(),
                        u.getPasswordHash(),
                        u.getRole(),
                        u.isActive()))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}

package com.pras.api.security;

import com.pras.api.auth.repository.AdminRepository;
import com.pras.api.enums.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AdminRepository adminRepository;

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        var admin = adminRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Invalid credentials"));

        return User.builder()
                .username(admin.getEmail())
                .password(admin.getPassword())
                .authorities(admin.getRole().name())
                .disabled(admin.getStatus() != Status.ACTIVE)
                .build();

    }

}
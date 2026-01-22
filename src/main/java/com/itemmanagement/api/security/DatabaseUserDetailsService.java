package com.itemmanagement.api.security;

import com.itemmanagement.api.model.UserEntity;
import com.itemmanagement.api.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Database-backed implementation of {@link UserDetailsService}.
 *
 * PURPOSE:
 * This component is responsible for loading user authentication data
 * (username, password and roles) from the database.
 *
 * CONTEXT:
 * This implementation exists to demonstrate a complete authentication
 * and RBAC (Role-Based Access Control) flow using Spring Security,
 * backed by a persistent data store.
 *
 * DESIGN NOTE:
 * This class represents the authentication boundary of the system.
 * In more advanced or real-world scenarios, this component could be
 * replaced by:
 * - An external IAM provider (Keycloak, Auth0, Okta)
 * - LDAP / Active Directory integration
 * - OAuth2 / OpenID Connect user services
 *
 * For the purpose of this application/challenge, a database-backed
 * {@link UserDetailsService} provides clarity, testability and
 * explicit control over roles and credentials.
 */
@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public DatabaseUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {

        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found")
                );

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole().replace("ROLE_", ""))
                .build();
    }
}

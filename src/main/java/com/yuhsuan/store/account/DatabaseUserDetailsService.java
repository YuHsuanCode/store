package com.yuhsuan.store.account;

import java.util.Locale;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

  private final AppUserRepository appUserRepository;

  public DatabaseUserDetailsService(AppUserRepository appUserRepository) {
    this.appUserRepository = appUserRepository;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    String key = username.strip().toLowerCase(Locale.ROOT);
    AppUser user =
        appUserRepository
            .findByEmailIgnoreCase(key)
            .orElseThrow(() -> new UsernameNotFoundException("Unknown user: " + username));
    if (user.getPasswordHash() == null || user.getPasswordHash().isBlank()) {
      throw new UsernameNotFoundException("This account has no password. Register again or contact support.");
    }
    return User.builder()
        .username(user.getEmail())
        .password(user.getPasswordHash())
        .roles("USER")
        .build();
  }
}

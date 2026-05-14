package com.yuhsuan.store.account;

import java.util.Locale;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppUserService {

  private final AppUserRepository appUserRepository;
  private final PasswordEncoder passwordEncoder;

  public AppUserService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
    this.appUserRepository = appUserRepository;
    this.passwordEncoder = passwordEncoder;
  }

  public Optional<AppUser> findByEmail(String email) {
    if (email == null || email.isBlank()) {
      return Optional.empty();
    }
    return appUserRepository.findByEmailIgnoreCase(email.strip().toLowerCase(Locale.ROOT));
  }

  @Transactional
  public AppUser registerLocal(String email, String rawPassword, String fullName, String phone) {
    if (rawPassword == null || rawPassword.length() < 8) {
      throw new IllegalArgumentException("Password must be at least 8 characters.");
    }
    String normalized = email.strip().toLowerCase(Locale.ROOT);
    if (appUserRepository.findByEmailIgnoreCase(normalized).isPresent()) {
      throw new IllegalArgumentException("That email is already registered.");
    }
    AppUser user = new AppUser();
    user.setEmail(normalized);
    user.setPasswordHash(passwordEncoder.encode(rawPassword));
    user.setFullName(fullName.strip());
    user.setPhone(phone != null ? phone.strip() : "");
    user.setAuthProvider("LOCAL");
    return appUserRepository.save(user);
  }

  @Transactional
  public AppUser updateProfile(String email, String fullName, String phone) {
    AppUser user =
        findByEmail(email).orElseThrow(() -> new IllegalStateException("User not found."));
    user.setFullName(fullName != null ? fullName.strip() : user.getFullName());
    user.setPhone(phone != null ? phone.strip() : "");
    return appUserRepository.save(user);
  }
}

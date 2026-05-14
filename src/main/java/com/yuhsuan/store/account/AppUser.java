package com.yuhsuan.store.account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "app_users")
public class AppUser {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 255)
  private String email;

  /** BCrypt hash; null for Google-only accounts until they set a password (not implemented). */
  @Column(name = "password_hash")
  private String passwordHash;

  @Column(name = "full_name", nullable = false, length = 200)
  private String fullName;

  @Column(length = 40)
  private String phone = "";

  /** LOCAL or GOOGLE */
  @Column(name = "auth_provider", nullable = false, length = 20)
  private String authProvider = "LOCAL";

  @Column(name = "oauth_subject", unique = true, length = 255)
  private String oauthSubject;

  public Long getId() {
    return id;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public void setPasswordHash(String passwordHash) {
    this.passwordHash = passwordHash;
  }

  public String getFullName() {
    return fullName;
  }

  public void setFullName(String fullName) {
    this.fullName = fullName;
  }

  public String getPhone() {
    return phone;
  }

  public void setPhone(String phone) {
    this.phone = phone != null ? phone : "";
  }

  public String getAuthProvider() {
    return authProvider;
  }

  public void setAuthProvider(String authProvider) {
    this.authProvider = authProvider;
  }

  public String getOauthSubject() {
    return oauthSubject;
  }

  public void setOauthSubject(String oauthSubject) {
    this.oauthSubject = oauthSubject;
  }
}

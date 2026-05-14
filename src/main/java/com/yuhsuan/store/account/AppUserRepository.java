package com.yuhsuan.store.account;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
/*
AppUserRepository is a repository for AppUser entities.
It extends JpaRepository, which provides many methods for CRUD operations.
*/
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

  Optional<AppUser> findByEmailIgnoreCase(String email);

  Optional<AppUser> findByOauthSubject(String oauthSubject);
}

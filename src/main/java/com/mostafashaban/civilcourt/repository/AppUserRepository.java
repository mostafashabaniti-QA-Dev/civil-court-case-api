package com.mostafashaban.civilcourt.repository;

import com.mostafashaban.civilcourt.domain.AppUser;
import com.mostafashaban.civilcourt.domain.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    List<AppUser> findByRoleOrderByUsernameAsc(Role role);
}

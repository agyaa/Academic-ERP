package com.esd.academicerp.repository;

import com.esd.academicerp.entity.AppUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    /** Spring Data builds the SQL from the method name: WHERE lower(email) = lower(?) */
    Optional<AppUser> findByEmailIgnoreCase(String email);
}

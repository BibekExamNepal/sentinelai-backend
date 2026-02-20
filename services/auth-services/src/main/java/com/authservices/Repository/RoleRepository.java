package com.authservices.Repository;

import com.authservices.Entity.Role;
import com.authservices.Enum.USER_ROLE;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, String> {

    Optional<Role> findByRole(USER_ROLE role);

    boolean existsByRole(USER_ROLE role);
}

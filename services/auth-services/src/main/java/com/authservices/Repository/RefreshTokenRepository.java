package com.authservices.Repository;

import com.authservices.Entity.RefreshToken;
import com.authservices.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {
    List<RefreshToken> findAllByUser(User user);
    List<RefreshToken> findAllByUserAndRevokedFalse(User user);

}

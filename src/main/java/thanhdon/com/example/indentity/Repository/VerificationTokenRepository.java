package thanhdon.com.example.indentity.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import thanhdon.com.example.indentity.entity.User;
import thanhdon.com.example.indentity.entity.VerificationToken;

@Repository
public interface VerificationTokenRepository extends JpaRepository<VerificationToken, String> {

  Optional<VerificationToken> findByToken(String token);

  Optional<VerificationToken> findByUser(User user);

  void deleteByUser(User user);
}
package thanhdon.com.example.indentity.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import thanhdon.com.example.indentity.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
  Boolean existsByEmail(String email);

  Optional<User> findByEmail(String email);
}
package thanhdon.com.example.indentity.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import thanhdon.com.example.indentity.entity.RevokedToken;


@Repository
public interface InvalidatedTokenRepository extends JpaRepository<RevokedToken, String> {}

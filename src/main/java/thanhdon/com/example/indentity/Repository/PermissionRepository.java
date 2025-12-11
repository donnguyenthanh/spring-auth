package thanhdon.com.example.indentity.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import thanhdon.com.example.indentity.entity.Permission;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, String> {

}

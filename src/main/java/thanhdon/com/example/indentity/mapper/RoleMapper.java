package thanhdon.com.example.indentity.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import thanhdon.com.example.indentity.dto.request.RoleRequest;
import thanhdon.com.example.indentity.dto.response.RoleResponse;
import thanhdon.com.example.indentity.entity.Role;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    @Mapping(target = "permissions", ignore = true)
    Role toRole(RoleRequest request);

    RoleResponse toRoleResponse(Role role);
}
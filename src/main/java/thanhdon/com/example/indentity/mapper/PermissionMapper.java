package thanhdon.com.example.indentity.mapper;



import org.mapstruct.Mapper;

import thanhdon.com.example.indentity.dto.request.PermissionRequest;
import thanhdon.com.example.indentity.dto.response.PermissionResponse;
import thanhdon.com.example.indentity.entity.Permission;



@Mapper(componentModel = "spring")
public interface PermissionMapper {
    Permission toPermission(PermissionRequest request);

    PermissionResponse toPermissionResponse(Permission permission);
}
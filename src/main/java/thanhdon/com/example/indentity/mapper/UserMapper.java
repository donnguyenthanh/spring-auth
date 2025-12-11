package thanhdon.com.example.indentity.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import thanhdon.com.example.indentity.dto.request.UserCreationRequest;
import thanhdon.com.example.indentity.dto.response.UserCreationResponse;
import thanhdon.com.example.indentity.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "roles", ignore = true)
  @Mapping(target = "emailVerified", ignore = true)
  User toUser(UserCreationRequest userCreationRequest);

  UserCreationResponse toUserCreationResponse(User user);
}
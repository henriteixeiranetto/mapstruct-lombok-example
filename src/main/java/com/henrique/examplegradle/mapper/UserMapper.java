package com.henrique.examplegradle.mapper;

import com.henrique.examplegradle.dto.UserDTO;
import com.henrique.examplegradle.model.UserModel;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface UserMapper {

    @Mapping(target = "code", source = "id")
    @Mapping(target = "username", source = "name")
    UserModel toModel(UserDTO dto);

    @InheritInverseConfiguration
    UserDTO toDTO(UserModel model);
}

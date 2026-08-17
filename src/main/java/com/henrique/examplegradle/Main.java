package com.henrique.examplegradle;

import com.henrique.examplegradle.dto.UserDTO;
import com.henrique.examplegradle.mapper.UserMapper;
import com.henrique.examplegradle.model.UserModel;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;

public class Main {

    private static final UserMapper MAPPER = Mappers.getMapper(UserMapper.class);

    public static void main(String[] args) {
        var model = new UserModel();
        model.setUsername("Mario");
        model.setCode(1);
        model.setBirthday(LocalDate.now().minusYears(30));
        System.out.println(MAPPER.toDTO(model));

        var dto = new UserDTO();
        dto.setName("Ana");
        dto.setId(2);
        dto.setBirthday(LocalDate.now().minusYears(40));
        System.out.println(MAPPER.toModel(dto));
    }
}
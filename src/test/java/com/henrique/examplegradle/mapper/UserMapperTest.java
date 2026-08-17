package com.henrique.examplegradle.mapper;

import com.henrique.examplegradle.dto.UserDTO;
import com.henrique.examplegradle.model.UserModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UserMapperTest {

    private static final LocalDate BIRTHDAY = LocalDate.of(1995, 3, 12);

    private final UserMapper mapper = Mappers.getMapper(UserMapper.class);

    @Test
    @DisplayName("toModel renomeia id para code e name para username")
    void toModelMapeiaTodosOsCampos() {
        UserDTO dto = new UserDTO();
        dto.setId(1);
        dto.setName("Mario");
        dto.setBirthday(BIRTHDAY);

        UserModel model = mapper.toModel(dto);

        assertAll(
                () -> assertEquals(1, model.getCode()),
                () -> assertEquals("Mario", model.getUsername()),
                () -> assertEquals(BIRTHDAY, model.getBirthday())
        );
    }

    @Test
    @DisplayName("toDTO renomeia code para id e username para name")
    void toDtoMapeiaTodosOsCampos() {
        UserModel model = new UserModel();
        model.setCode(2);
        model.setUsername("Ana");
        model.setBirthday(BIRTHDAY);

        UserDTO dto = mapper.toDTO(model);

        assertAll(
                () -> assertEquals(2, dto.getId()),
                () -> assertEquals("Ana", dto.getName()),
                () -> assertEquals(BIRTHDAY, dto.getBirthday())
        );
    }

    @Test
    @DisplayName("Converter para model e voltar preserva o DTO original")
    void idaEVoltaPreservaODto() {
        UserDTO original = new UserDTO();
        original.setId(7);
        original.setName("Joana");
        original.setBirthday(BIRTHDAY);

        UserDTO resultado = mapper.toDTO(mapper.toModel(original));

        assertEquals(original, resultado);
    }

    @Test
    @DisplayName("Converter para DTO e voltar preserva o model original")
    void idaEVoltaPreservaOModel() {
        UserModel original = new UserModel();
        original.setCode(9);
        original.setUsername("Bruno");
        original.setBirthday(BIRTHDAY);

        UserModel resultado = mapper.toModel(mapper.toDTO(original));

        assertEquals(original, resultado);
    }

    @Test
    @DisplayName("Entrada nula devolve nulo nos dois sentidos")
    void entradaNulaDevolveNulo() {
        assertAll(
                () -> assertNull(mapper.toModel(null)),
                () -> assertNull(mapper.toDTO(null))
        );
    }
}

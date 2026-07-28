package com.kristian.bibliotecaapi.api.converter;

import com.kristian.bibliotecaapi.api.request.AutorInDTOFixture;
import com.kristian.bibliotecaapi.business.converter.AutorUpdateConverter;
import com.kristian.bibliotecaapi.business.request.AutorInDTO;
import com.kristian.bibliotecaapi.infrastructure.entity.AutorEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;


@ExtendWith(MockitoExtension.class)
public class AutorUpdateConverterTest {

    private AutorUpdateConverter converter;
    private AutorEntity autor;
    private AutorEntity autorEsperado;
    private AutorInDTO autorInDTO;

    LocalDate dataNascimento;

    @BeforeEach
    public void setUp() {
        converter = Mappers.getMapper(AutorUpdateConverter.class);
        dataNascimento = LocalDate.of(1990, 1, 1);
        autor = AutorEntity.builder()
                .id(124L)
                .nome("Claudio")
                .sexo("Masculino")
                .email("claudin33@gmail.com")
                .senha("123456")
                .dataNascimento(dataNascimento)
                .paisOrigem("Brasil")
                .cpf("12345678901")
                .build();
        autorInDTO = AutorInDTOFixture.build(
                "Jubileu", null, "bile@gmail.com",
                null, dataNascimento, null, "12345678901");

        autorEsperado = AutorEntity.builder()
                .id(124L)
                .nome("Jubileu")
                .sexo("Masculino")
                .email("bile@gmail.com")
                .senha("123456")
                .dataNascimento(dataNascimento)
                .paisOrigem("Brasil")
                .cpf("12345678901")
                .build();
    }

    @Test
    void deveAtualizarAutorEntity() {

        AutorEntity entity = converter.updateAutor(autorInDTO, autor);
        assertThat(entity)
                .usingRecursiveComparison()
                .isEqualTo(autorEsperado);
    }
}

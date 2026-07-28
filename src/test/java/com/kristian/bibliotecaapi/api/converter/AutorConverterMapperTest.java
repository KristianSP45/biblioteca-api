package com.kristian.bibliotecaapi.api.converter;

import com.kristian.bibliotecaapi.api.request.AutorInDTOFixture;
import com.kristian.bibliotecaapi.api.response.AutorOutDTOFixture;
import com.kristian.bibliotecaapi.business.converter.AutorConverterMapper;
import com.kristian.bibliotecaapi.business.request.AutorInDTO;
import com.kristian.bibliotecaapi.business.response.AutorOutDTO;
import com.kristian.bibliotecaapi.infrastructure.entity.AutorEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
public class AutorConverterMapperTest {

    private AutorConverterMapper mapper;
    private AutorEntity autor;
    private AutorInDTO autorInDTO;
    private AutorOutDTO autorOutDTO;

    private LocalDate dataNascimento;


    @BeforeEach
    public void setUp() {
        mapper = Mappers.getMapper(AutorConverterMapper.class);
        dataNascimento = LocalDate.of(1990, 1, 1);
        autor = AutorEntity.builder()
                .nome("Claudio")
                .sexo("Masculino")
                .email("claudin33@gmail.com")
                .senha("123456")
                .dataNascimento(dataNascimento)
                .paisOrigem("Brasil")
                .cpf("12345678901")
                .build();
        autorInDTO = AutorInDTOFixture.build(
                "Claudio", "Masculino", "claudin33@gmail.com",
                "123456", dataNascimento, "Brasil", "12345678901");
        autorOutDTO = AutorOutDTOFixture.build(
                124L,"Claudio", "Masculino",
                "claudin33@gmail.com", dataNascimento,
                "Brasil", "12345678901");
    }

    @Test
    void deveConveterParaAutorDTO(){
        autor.setId(124L);

        AutorOutDTO dto = mapper.paraDTO(autor);
        assertThat(dto)
                .usingRecursiveComparison()
                .isEqualTo(autorOutDTO);
    }

    @Test
    void deveConveterParaAutorEntity(){

        AutorEntity entity =  mapper.paraEntity(autorInDTO);
        assertThat(entity)
        .usingRecursiveComparison()
                .isEqualTo(autor);
    }
}

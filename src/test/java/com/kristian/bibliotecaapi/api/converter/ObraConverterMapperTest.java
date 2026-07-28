package com.kristian.bibliotecaapi.api.converter;

import com.kristian.bibliotecaapi.api.request.ObraInDTOFixture;
import com.kristian.bibliotecaapi.api.response.ObraOutDTOFixture;
import com.kristian.bibliotecaapi.business.converter.ObraConverterMapper;
import com.kristian.bibliotecaapi.business.request.ObraInDTO;
import com.kristian.bibliotecaapi.business.response.ObraOutDTO;
import com.kristian.bibliotecaapi.infrastructure.entity.ObraEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
public class ObraConverterMapperTest {

    private ObraConverterMapper mapper;
    private ObraEntity obra;
    private ObraInDTO obraInDTO;
    private ObraOutDTO obraOutDTO;

    LocalDate dataPublicacao;

    @BeforeEach
    public void setUp() {
        mapper = Mappers.getMapper(ObraConverterMapper.class);
        dataPublicacao = LocalDate.of(2020, 1, 1);
        obra = ObraEntity.builder()
                .nome("Livro Colaborativo")
                .descricao("Obra criada para testar relacionamento entre múltiplos autores.")
                .dataPublicacao(dataPublicacao)
                .build();
        obraInDTO = ObraInDTOFixture.build("Livro Colaborativo",
                "Obra criada para testar relacionamento entre múltiplos autores.",
                dataPublicacao);
        obraOutDTO = ObraOutDTOFixture.build(568L, "Livro Colaborativo",
                "Obra criada para testar relacionamento entre múltiplos autores.",
                dataPublicacao);
    }

    @Test
    void deveConverterParaObraDTO(){
        obra.setId(568L);

        ObraOutDTO dto = mapper.paraDTO(obra);
        assertThat(dto)
        .usingRecursiveComparison()
                .isEqualTo(obraOutDTO);
    }

    @Test
    void deveConverterParaObraEntity(){

        ObraEntity entity = mapper.paraEntity(obraInDTO);
        assertThat(entity)
        .usingRecursiveComparison()
                .isEqualTo(obra);
    }
}

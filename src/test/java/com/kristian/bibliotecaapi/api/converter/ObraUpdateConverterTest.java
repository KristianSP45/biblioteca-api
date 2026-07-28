package com.kristian.bibliotecaapi.api.converter;

import com.kristian.bibliotecaapi.api.request.ObraInDTOFixture;
import com.kristian.bibliotecaapi.business.converter.ObraUpdateConverter;
import com.kristian.bibliotecaapi.business.request.ObraInDTO;
import com.kristian.bibliotecaapi.infrastructure.entity.ObraEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
public class ObraUpdateConverterTest {

    private ObraUpdateConverter converter;
    private ObraEntity obra;
    private ObraEntity obraEsperada;
    private ObraInDTO obraInDTO;

    LocalDate dataPublicacao;

    @BeforeEach
    public void setUp() {
        converter = Mappers.getMapper(ObraUpdateConverter.class);
        dataPublicacao = LocalDate.of(2020, 1, 1);
        obra = ObraEntity.builder()
                .id(568L)
                .nome("Livro Colaborativo")
                .descricao("Obra criada para testar relacionamento entre múltiplos autores.")
                .dataPublicacao(dataPublicacao)
                .build();
        obraInDTO = ObraInDTOFixture.build(null,
                "Obra com o intuito de juntar autores.",
                null);

        obraEsperada = ObraEntity.builder()
                .id(568L)
                .nome("Livro Colaborativo")
                .descricao("Obra com o intuito de juntar autores.")
                .dataPublicacao(dataPublicacao)
                .build();
    }

    @Test
    void deveAtualizarObraEntity() {

        ObraEntity entity = converter.updateObra(obraInDTO, obra);
        assertThat(entity)
                .usingRecursiveComparison()
                .isEqualTo(obraEsperada);
    }
}

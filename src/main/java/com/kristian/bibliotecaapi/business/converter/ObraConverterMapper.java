package com.kristian.bibliotecaapi.business.converter;

import com.kristian.bibliotecaapi.business.request.ObraInDTO;
import com.kristian.bibliotecaapi.business.response.ObraOutDTO;
import com.kristian.bibliotecaapi.infrastructure.entity.ObraEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper(componentModel = "spring")
@Component
public interface ObraConverterMapper {

    @Mapping(source = "dataPublicacao", target = "dataPublicacao")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "autores", ignore = true)

    ObraEntity paraEntity(ObraInDTO obraInDTO);

    ObraOutDTO paraDTO(ObraEntity obraEntity);

    List<ObraOutDTO> paraOutDTO(List<ObraEntity> obraEntity);
}

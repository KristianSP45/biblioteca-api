package com.kristian.bibliotecaapi.business.converter;

import com.kristian.bibliotecaapi.business.request.AutorInDTO;
import com.kristian.bibliotecaapi.business.response.AutorOutDTO;
import com.kristian.bibliotecaapi.infrastructure.entity.AutorEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper(componentModel = "spring")
@Component
public interface AutorConverterMapper {

    @Mapping(source = "dataNascimento", target = "dataNascimento")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "obras", ignore = true)
    AutorEntity paraEntity(AutorInDTO autorInDTO);

    AutorOutDTO paraDTO(AutorEntity autorEntity);

    List<AutorOutDTO> paraOutDTO(List<AutorEntity> autorEntity);
}

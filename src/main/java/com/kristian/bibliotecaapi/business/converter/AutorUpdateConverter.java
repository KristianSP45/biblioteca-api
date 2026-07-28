package com.kristian.bibliotecaapi.business.converter;

import com.kristian.bibliotecaapi.business.request.AutorInDTO;
import com.kristian.bibliotecaapi.infrastructure.entity.AutorEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "Spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AutorUpdateConverter {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "obras", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    AutorEntity updateAutor(AutorInDTO autorInDTO, @MappingTarget AutorEntity autorEntity);
}

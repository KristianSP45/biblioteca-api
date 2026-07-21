package com.kristian.bibliotecaapi.business.converter;

import com.kristian.bibliotecaapi.business.request.AutorInDTO;
import com.kristian.bibliotecaapi.infrastructure.entity.AutorEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "Spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AutorUpdateConverter {

    void updateAutore(AutorInDTO autorInDTO, @MappingTarget AutorEntity autorEntity);
}

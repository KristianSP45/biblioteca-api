package com.kristian.bibliotecaapi.business.converter;

import com.kristian.bibliotecaapi.business.request.ObraInDTO;
import com.kristian.bibliotecaapi.infrastructure.entity.ObraEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "Spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ObraUpdateConverter {

    void updateObra(ObraInDTO obraInDTO, @MappingTarget ObraEntity obraEntity);
}

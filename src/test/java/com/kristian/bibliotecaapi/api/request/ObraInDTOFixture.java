package com.kristian.bibliotecaapi.api.request;

import com.kristian.bibliotecaapi.business.request.ObraInDTO;

import java.time.LocalDate;

public class ObraInDTOFixture {

    public static ObraInDTO build(
            String nome,
            String descricao,
            LocalDate dataPublicacao
    ){
        return new ObraInDTO(nome, descricao, dataPublicacao);
    }
}

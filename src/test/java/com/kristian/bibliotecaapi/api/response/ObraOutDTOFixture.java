package com.kristian.bibliotecaapi.api.response;

import com.kristian.bibliotecaapi.business.response.ObraOutDTO;

import java.time.LocalDate;

public class ObraOutDTOFixture {

    public static ObraOutDTO build(
            Long id,
            String nome,
            String descricao,
            LocalDate dataPublicacao
    ){
        return new ObraOutDTO(id, nome, descricao, dataPublicacao);
    }
}

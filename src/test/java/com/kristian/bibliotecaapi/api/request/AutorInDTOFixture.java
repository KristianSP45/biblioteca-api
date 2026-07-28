package com.kristian.bibliotecaapi.api.request;

import com.kristian.bibliotecaapi.business.request.AutorInDTO;

import java.time.LocalDate;

public class AutorInDTOFixture {

    public static AutorInDTO build(
            String nome,
            String sexo,
            String email,
            String senha,
            LocalDate dataNascimento,
            String paisOrigem,
            String cpf
    ){
        return new AutorInDTO(
                nome, sexo, email, senha, dataNascimento, paisOrigem, cpf);
    }
}

package com.kristian.bibliotecaapi.api.response;

import com.kristian.bibliotecaapi.business.response.AutorOutDTO;

import java.time.LocalDate;

public class AutorOutDTOFixture {

    public static AutorOutDTO build(
             Long id,
             String nome,
             String sexo,
             String email,
             LocalDate dataNascimento,
             String paisOrigem,
             String cpf
    ){
        return new AutorOutDTO(id, nome, sexo, email, dataNascimento, paisOrigem, cpf);
    }
}

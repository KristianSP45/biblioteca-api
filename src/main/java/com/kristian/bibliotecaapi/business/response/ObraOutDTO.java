package com.kristian.bibliotecaapi.business.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ObraOutDTO {

    private Long id;
    private String nome;
    private String descricao;
    private LocalDate dataPublicacao;
}

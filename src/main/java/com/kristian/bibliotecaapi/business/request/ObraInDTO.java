package com.kristian.bibliotecaapi.business.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ObraInDTO {

    @NotBlank(message = "Nome é obrigatório.")
    private String nome;
    private String descricao;
    @NotBlank(message = "Data de Publicação é obrigatório.")
    private LocalDate dataPublicacao;
}

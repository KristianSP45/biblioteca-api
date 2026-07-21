package com.kristian.bibliotecaapi.business.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.processing.Pattern;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AutorInDTO {

    @NotBlank(message = "Nome é obrigatório.")
    private String nome;
    private String sexo;
    @NotBlank(message = "Email é obrigatório.")
    private String email;
    @NotBlank(message = "Senha é obrigatório.")
    private String senha;
    @Past
    private LocalDate dataNascimento;
    @NotBlank(message = "Pais é obrigatório.")
    private String paisOrigem;
    private String cpf;
}

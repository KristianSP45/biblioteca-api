package com.kristian.bibliotecaapi.api.request;

import com.kristian.bibliotecaapi.business.request.LoginRequestDTO;

public class LoginRequestDTOFixture {

    public static LoginRequestDTO build(
            String email,
            String senha
    ){
        return new LoginRequestDTO(email,senha);
    }
}

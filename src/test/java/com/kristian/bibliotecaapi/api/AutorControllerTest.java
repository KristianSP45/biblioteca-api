package com.kristian.bibliotecaapi.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kristian.bibliotecaapi.api.request.AutorInDTOFixture;
import com.kristian.bibliotecaapi.api.response.AutorOutDTOFixture;
import com.kristian.bibliotecaapi.business.AutorService;
import com.kristian.bibliotecaapi.business.request.AutorInDTO;
import com.kristian.bibliotecaapi.business.request.LoginRequestDTO;
import com.kristian.bibliotecaapi.business.response.AutorOutDTO;
import com.kristian.bibliotecaapi.controller.AutorController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class AutorControllerTest {

    @InjectMocks
    private AutorController autorController;
    @Mock
    private AutorService autorService;

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper =
            new ObjectMapper().findAndRegisterModules();

    private AutorInDTO autorIn;
    private AutorInDTO autorInEsperado;
    private AutorOutDTO autorOut;
    private AutorOutDTO autorOutEsperado;
    private String json;
    private String json2;
    private String url;
    private LocalDate dataNascimento;
    private String email;

    @BeforeEach
    public void setUp() throws JsonProcessingException {
        dataNascimento = LocalDate.of(1990, 1, 1);
        url = "/autores";
        email = "claudin33@gmail.com";
        mockMvc = MockMvcBuilders
                .standaloneSetup(autorController)
                .alwaysDo(print())
                .build();

        autorIn = AutorInDTOFixture.build(
                "Claudio", "Masculino", email,
                "123456", dataNascimento, "Brasil", "12345678901");
        autorOut = AutorOutDTOFixture.build(
                124L,"Claudio", "Masculino",
                email, dataNascimento,
                "Brasil", "12345678901");

        autorInEsperado = AutorInDTOFixture.build(
                "Jubileu", null, "bile@gmail.com",
                null, dataNascimento, null, "12345678901");
        autorOutEsperado = AutorOutDTOFixture.build(124L,
                "Jubileu", "Masculino", "bile@gmail.com",
                dataNascimento, "Brasil", "12345678901");

        json = objectMapper.writeValueAsString(autorIn);
        json2 = objectMapper.writeValueAsString(autorInEsperado);
    }

    @Test
    void deveSalvarAutoresComSucesso() throws Exception {
        when(autorService.salvarAutor(any(AutorInDTO.class))).thenReturn(autorOut);

        mockMvc.perform(post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(json)
        ).andExpect(status().isOk());

        verify(autorService).salvarAutor(any(AutorInDTO.class));
        verifyNoMoreInteractions(autorService);
    }

    @Test
    void deveRetornarBadRequestCasoBodyNull() throws Exception {

        mockMvc.perform(post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());

        verifyNoInteractions(autorService);
    }

    @Test
    void deveFazerLoginComSucesso() throws Exception {
        when(autorService.autenticarAutor(any(LoginRequestDTO.class))).thenReturn("Bearer token123");

        mockMvc.perform(post("/autores/login")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(json)
        ).andExpect(status().isOk());

        verify(autorService).autenticarAutor(any(LoginRequestDTO.class));
        verifyNoMoreInteractions(autorService);
    }

    @Test
    void deveRetornarBadRequestCasoLoginNull() throws Exception {

        mockMvc.perform(post("/autores/login")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());

        verifyNoInteractions(autorService);
    }

    @Test
    void deveBuscarAutorPorObraComSucesso() throws Exception {
        when(autorService.buscarAutorPorObras(568L)).thenReturn(List.of(autorOut));

        mockMvc.perform(get(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .param("id", String.valueOf(568L))
        ).andExpect(status().isOk());

        verify(autorService).buscarAutorPorObras(568L);
        verifyNoMoreInteractions(autorService);
    }

    @Test
    void deveRetornarBadRequestCasoIdNull() throws Exception {

        mockMvc.perform(get(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());

        verifyNoInteractions(autorService);
    }

    @Test
    void deveAtualizarAutorComSucesso() throws Exception {
        when(autorService.atualizarAutor(eq("Bearer token"), any(AutorInDTO.class)))
                .thenReturn(autorOutEsperado);

        mockMvc.perform(put(url)
                .header("Authorization", "Bearer token")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(json2)
        ).andExpect(status().isOk());

        verify(autorService).atualizarAutor(eq("Bearer token"), any(AutorInDTO.class));
        verifyNoMoreInteractions(autorService);
    }

    @Test
    void deveRetornarBadRequestCasoHeaderEBodyNull() throws Exception {

        mockMvc.perform(put(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());

        verifyNoInteractions(autorService);
    }

    @Test
    void deveDeletarAutorComSucesso() throws Exception {
        doNothing().when(autorService).deletarAutor(email);

        mockMvc.perform(delete(url + "/" + email)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk());

        verify(autorService).deletarAutor(email);
        verifyNoMoreInteractions(autorService);
    }

}

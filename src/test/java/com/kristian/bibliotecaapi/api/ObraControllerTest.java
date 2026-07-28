package com.kristian.bibliotecaapi.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kristian.bibliotecaapi.api.request.AutorInDTOFixture;
import com.kristian.bibliotecaapi.api.request.ObraInDTOFixture;
import com.kristian.bibliotecaapi.api.response.AutorOutDTOFixture;
import com.kristian.bibliotecaapi.api.response.ObraOutDTOFixture;
import com.kristian.bibliotecaapi.business.ObraService;
import com.kristian.bibliotecaapi.business.request.AutorInDTO;
import com.kristian.bibliotecaapi.business.request.ObraInDTO;
import com.kristian.bibliotecaapi.business.response.AutorOutDTO;
import com.kristian.bibliotecaapi.business.response.ObraOutDTO;
import com.kristian.bibliotecaapi.controller.ObraController;
import com.kristian.bibliotecaapi.infrastructure.entity.AutorEntity;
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
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class ObraControllerTest {

    @InjectMocks
    private ObraController obraController;
    @Mock
    private ObraService obraService;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper =
            new ObjectMapper().findAndRegisterModules();

    private String url;
    private String json;
    private String json2;
    private LocalDate dataPublicacao;
    private String email;
    private Long idO;
    private Long idA;
    private ObraInDTO obraInDTO;
    private ObraInDTO obraInEsperado;
    private ObraOutDTO obraOutDTO;
    private ObraOutDTO obraOutEsperado;

    @BeforeEach
    public void setUp() throws JsonProcessingException {
        mockMvc = MockMvcBuilders
                .standaloneSetup(obraController)
                .alwaysDo(print())
                .build();

        url = "/obras";
        dataPublicacao = LocalDate.of(2020, 1, 1);
        email = "claudin33@gmail.com";
        idO = 568L;
        idA = 124L;

        obraInDTO = ObraInDTOFixture.build("Livro Colaborativo",
                "Obra criada para testar relacionamento entre múltiplos autores.",
                dataPublicacao);
        obraOutDTO = ObraOutDTOFixture.build(idO, "Livro Colaborativo",
                "Obra criada para testar relacionamento entre múltiplos autores.",
                dataPublicacao);

        obraInEsperado = ObraInDTOFixture.build("Livro Conjunto",
                "Obra com objetivo de juntar dois autores",
                null);
        obraOutEsperado = ObraOutDTOFixture.build(568L, "Livro Conjunto",
                "Obra com objetivo de juntar dois autores",
                dataPublicacao);

        json = objectMapper.writeValueAsString(obraInDTO);
        json2 = objectMapper.writeValueAsString(obraInEsperado);
    }

    @Test
    void deveSalvarObraComSucesso() throws Exception {
        when(obraService.salvarObra(eq("Bearer token123"), any(ObraInDTO.class))).thenReturn(obraOutDTO);

        mockMvc.perform(post(url)
                .header("Authorization", "Bearer token123")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(json)
        ).andExpect(status().isOk());

        verify(obraService).salvarObra(eq("Bearer token123"), any(ObraInDTO.class));
        verifyNoMoreInteractions(obraService);
    }

    @Test
    void deveRetornarBadRequestCasoBodyNullAoSalvar() throws Exception {
        mockMvc.perform(post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());

        verifyNoInteractions(obraService);
    }

    @Test
    void deveBuscarObraPorAutoresComSucesso() throws Exception {
        when(obraService.buscarObraPorAutor(idO)).thenReturn(List.of(obraOutDTO));

        mockMvc.perform(get(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .param("id", idO.toString())
        ).andExpect(status().isOk());

        verify(obraService).buscarObraPorAutor(idO);
        verifyNoMoreInteractions(obraService);
    }

    @Test
    void deveRetornarBadRequestCasoBodyNullAoBuscar() throws Exception {
        mockMvc.perform(get(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());

        verifyNoInteractions(obraService);
    }

    @Test
    void deveAtualizarObraComSucesso() throws Exception {
        when(obraService.atualizarObra(eq(idO), any(ObraInDTO.class))).thenReturn(obraOutEsperado);

        mockMvc.perform(put(url)
        .contentType(MediaType.APPLICATION_JSON)
        .accept(MediaType.APPLICATION_JSON)
                        .param("id", idO.toString())
        .content(json2)
        ).andExpect(status().isOk());

        verify(obraService).atualizarObra(eq(idO), any(ObraInDTO.class));
        verifyNoMoreInteractions(obraService);
    }

    @Test
    void deveAdicionarAutorEmObraComSucesso() throws Exception {
        doNothing().when(obraService).adicionarAutorEmObra(idO, idA);

        mockMvc.perform(patch(url + "/" + idO + "/autores/" + idA)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk());

        verify(obraService).adicionarAutorEmObra(idO, idA);
        verifyNoMoreInteractions(obraService);
    }

    @Test
    void deveRetornarBadRequestCasoIdNullAoAtualizar() throws Exception {

        mockMvc.perform(patch(url + "/" + null + "/autores/" + null)
        .contentType(MediaType.APPLICATION_JSON)
        .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());

        verifyNoInteractions(obraService);
    }

    @Test
    void deveDeletarObraComSucesso() throws Exception {
        doNothing().when(obraService).deletarObra(idO);

        mockMvc.perform(delete(url + "/" + idO)
        .contentType(MediaType.APPLICATION_JSON)
        .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk());

        verify(obraService).deletarObra(idO);
        verifyNoMoreInteractions(obraService);
    }
}

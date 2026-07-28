package com.kristian.bibliotecaapi.api.business;

import com.kristian.bibliotecaapi.api.request.AutorInDTOFixture;
import com.kristian.bibliotecaapi.api.request.ObraInDTOFixture;
import com.kristian.bibliotecaapi.api.response.AutorOutDTOFixture;
import com.kristian.bibliotecaapi.api.response.ObraOutDTOFixture;
import com.kristian.bibliotecaapi.business.ObraService;
import com.kristian.bibliotecaapi.business.converter.ObraConverterMapper;
import com.kristian.bibliotecaapi.business.converter.ObraUpdateConverter;
import com.kristian.bibliotecaapi.business.request.AutorInDTO;
import com.kristian.bibliotecaapi.business.request.ObraInDTO;
import com.kristian.bibliotecaapi.business.response.AutorOutDTO;
import com.kristian.bibliotecaapi.business.response.ObraOutDTO;
import com.kristian.bibliotecaapi.infrastructure.entity.AutorEntity;
import com.kristian.bibliotecaapi.infrastructure.entity.ObraEntity;
import com.kristian.bibliotecaapi.infrastructure.exceptions.ResourceNotFoundException;
import com.kristian.bibliotecaapi.infrastructure.repository.AutorRepository;
import com.kristian.bibliotecaapi.infrastructure.repository.ObraRepository;
import com.kristian.bibliotecaapi.infrastructure.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ObraServiceTest {

    @InjectMocks
    private ObraService obraService;
    @Mock
    private ObraRepository obraRepository;
    @Mock
    private AutorRepository autorRepository;
    @Mock
    private ObraConverterMapper converterMapper;
    @Mock
    private ObraUpdateConverter updateConverter;
    @Mock
    private JwtUtil jwtUtil;

    ObraEntity obra;
    ObraInDTO obraInDTO;
    ObraInDTO obraInEsperado;
    ObraOutDTO obraOutDTO;
    ObraOutDTO obraOutEsperado;
    AutorEntity autor;
    AutorInDTO autorIn;
    AutorOutDTO autorOut;


    private LocalDate dataPublicacao;
    private LocalDate dataNascimento;
    private String email;

    @BeforeEach
    public void setUp() {
        dataPublicacao = LocalDate.of(2020, 1, 1);
        dataNascimento = LocalDate.of(1990, 1, 1);
        email = "claudin33@gmail.com";

        obra = ObraEntity.builder()
                .nome("Livro Colaborativo")
                .descricao("Obra criada para testar relacionamento entre múltiplos autores.")
                .dataPublicacao(dataPublicacao)
                .build();
        obraInDTO = ObraInDTOFixture.build("Livro Colaborativo",
                "Obra criada para testar relacionamento entre múltiplos autores.",
                dataPublicacao);
        obraOutDTO = ObraOutDTOFixture.build(568L, "Livro Colaborativo",
                "Obra criada para testar relacionamento entre múltiplos autores.",
                dataPublicacao);

        obraInEsperado = ObraInDTOFixture.build("Livro Conjunto",
                "Obra com objetivo de juntar dois autores",
                null);
        obraOutEsperado = ObraOutDTOFixture.build(568L, "Livro Conjunto",
                "Obra com objetivo de juntar dois autores",
                dataPublicacao);

        autor = AutorEntity.builder()
                .nome("Claudio")
                .sexo("Masculino")
                .email(email)
                .senha("123456")
                .dataNascimento(dataNascimento)
                .paisOrigem("Brasil")
                .cpf("12345678901")
                .build();
        autorIn = AutorInDTOFixture.build(
                "Claudio", "Masculino", email,
                "123456", dataNascimento, "Brasil", "12345678901");
        autorOut = AutorOutDTOFixture.build(
                124L,"Claudio", "Masculino",
                email, dataNascimento,
                "Brasil", "12345678901");
    }

    @Test
    void deveSalvarObraComSucesso() {
        when(jwtUtil.extractUsername("token123")).thenReturn(email);
        when(autorRepository.findByEmail(email)).thenReturn(Optional.of(autor));
        when(converterMapper.paraEntity(obraInDTO)).thenReturn(obra);
        when(obraRepository.save(obra)).thenReturn(obra);
        when(converterMapper.paraDTO(obra)).thenReturn(obraOutDTO);

        ObraOutDTO dto = obraService.salvarObra(
                "Bearer token123", obraInDTO);

        assertThat(dto)
                .usingRecursiveComparison()
                .isEqualTo(obraOutDTO);

        verify(jwtUtil).extractUsername("token123");
        verify(autorRepository).findByEmail(email);
        verify(converterMapper).paraEntity(obraInDTO);
        verify(obraRepository).save(obra);
        verify(converterMapper).paraDTO(obra);
        verifyNoMoreInteractions(
                jwtUtil, autorRepository, obraRepository, converterMapper);
    }

    @Test
    void deveGerarExcecaoCasoAutorInexistente() {
        when(jwtUtil.extractUsername("token123")).thenReturn(email);
        when(autorRepository.findByEmail(email)).thenReturn(Optional.empty());

        ResourceNotFoundException e = assertThrows(
                ResourceNotFoundException.class, () -> obraService.salvarObra("Bearer token123", obraInDTO));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Autor não encontrado."));
        verify(jwtUtil).extractUsername("token123");
        verify(autorRepository).findByEmail(email);
        verifyNoMoreInteractions(jwtUtil, autorRepository);
    }

    @Test
    void deveBuscarObraPorAutor() {
        when(obraRepository.findByAutoresId(124L)).thenReturn(List.of(obra));
        when(converterMapper.paraOutDTO(List.of(obra))).thenReturn(List.of(obraOutDTO));

        List<ObraOutDTO> dto = obraService.buscarObraPorAutor(124L);

        assertThat(dto)
                .usingRecursiveComparison()
                .isEqualTo(List.of(obraOutDTO));

        verify(obraRepository).findByAutoresId(124L);
        verify(converterMapper).paraOutDTO(List.of(obra));
        verifyNoMoreInteractions(obraRepository, converterMapper);
    }

    @Test
    void deveGerarExcecaoAoBuscarObraPorAutor() {
        when(obraRepository.findByAutoresId(124L)).thenReturn(List.of(obra));
        when(converterMapper.paraOutDTO(List.of(obra)))
                .thenThrow(new ResourceNotFoundException("ID não encontrado"));

        ResourceNotFoundException e = assertThrows(
                ResourceNotFoundException.class, () -> obraService.buscarObraPorAutor(124L));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("ID não encontrado"));
        verify(obraRepository).findByAutoresId(124L);
        verify(converterMapper).paraOutDTO(List.of(obra));
        verifyNoMoreInteractions(obraRepository, converterMapper);
    }

    @Test
    void deveAtualizarObra() {
        obra.setId(568L);

        when(obraRepository.findById(568L)).thenReturn(Optional.of(obra));
        when(updateConverter.updateObra(obraInEsperado, obra))
                .thenReturn(obra);
        when(obraRepository.save(obra)).thenReturn(obra);
        when(converterMapper.paraDTO(obra)).thenReturn(obraOutEsperado);

        ObraOutDTO dto = obraService.atualizarObra(568L, obraInEsperado);

        assertThat(dto)
        .usingRecursiveComparison()
                .isEqualTo(obraOutEsperado);
        verify(obraRepository).findById(568L);
        verify(updateConverter).updateObra(obraInEsperado, obra);
        verify(obraRepository).save(obra);
        verify(converterMapper).paraDTO(obra);
        verifyNoMoreInteractions(
                obraRepository, converterMapper, updateConverter);
    }

    @Test
    void deveGerarExcecaoAoAtualizarObra() {
        when(obraRepository.findById(568L)).thenReturn(Optional.of(obra));
        when(updateConverter.updateObra(obraInEsperado, obra))
                .thenThrow(new ResourceNotFoundException("ID não encontrado"));

        ResourceNotFoundException e = assertThrows(
                ResourceNotFoundException.class, () -> obraService.atualizarObra(568L, obraInEsperado));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("ID não encontrado"));
        verify(obraRepository).findById(568L);
        verify(updateConverter).updateObra(obraInEsperado, obra);
        verifyNoMoreInteractions(obraRepository, updateConverter);
    }

    @Test
    void deveAdicionarAutorEmObra() throws Exception {
        when(obraRepository.findById(568L)).thenReturn(Optional.of(obra));
        when(autorRepository.findById(124L)).thenReturn(Optional.of(autor));
        when(obraRepository.save(obra)).thenReturn(obra);

        obraService.adicionarAutorEmObra(568L, 124L);

        verify(obraRepository).findById(568L);
        verify(autorRepository).findById(124L);
        verify(obraRepository).save(obra);
        verifyNoMoreInteractions(obraRepository, autorRepository);
    }

    @Test
    void deveGerarExcecaoCasoIdObraInvalido(){
        when(obraRepository.findById(568L)).thenThrow(new ResourceNotFoundException("ID não encontrado"));

        ResourceNotFoundException e = assertThrows(
                ResourceNotFoundException.class, () -> obraService.adicionarAutorEmObra(568L, 124L));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("ID não encontrado"));
        verify(obraRepository).findById(568L);
        verifyNoMoreInteractions(obraRepository);
    }

    @Test
    void deveGerarExcecaoCasoIdAutorInvalido(){
        when(obraRepository.findById(568L)).thenReturn(Optional.of(obra));
        when(autorRepository.findById(124L)).thenThrow(new ResourceNotFoundException("Autor não encontrado."));

        ResourceNotFoundException e = assertThrows(
                ResourceNotFoundException.class, () -> obraService.adicionarAutorEmObra(568L, 124L));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Autor não encontrado."));
        verify(obraRepository).findById(568L);
        verify(autorRepository).findById(124L);
        verifyNoMoreInteractions(obraRepository,  autorRepository);
    }

    @Test
    void deveDeletarObraComSucesso(){
        doNothing().when(obraRepository).deleteById(568L);

        obraService.deletarObra(568L);

        verify(obraRepository).deleteById(568L);
        verifyNoMoreInteractions(obraRepository);
    }
    /*public void deletarObra(Long id) {
        repository.deleteById(id);
    }*/
}

package com.kristian.bibliotecaapi.api.business;

import com.kristian.bibliotecaapi.api.request.AutorInDTOFixture;
import com.kristian.bibliotecaapi.api.request.LoginRequestDTOFixture;
import com.kristian.bibliotecaapi.api.request.ObraInDTOFixture;
import com.kristian.bibliotecaapi.api.response.AutorOutDTOFixture;
import com.kristian.bibliotecaapi.api.response.ObraOutDTOFixture;
import com.kristian.bibliotecaapi.business.AutorService;
import com.kristian.bibliotecaapi.business.converter.AutorConverterMapper;
import com.kristian.bibliotecaapi.business.converter.AutorUpdateConverter;
import com.kristian.bibliotecaapi.business.request.AutorInDTO;
import com.kristian.bibliotecaapi.business.request.LoginRequestDTO;
import com.kristian.bibliotecaapi.business.request.ObraInDTO;
import com.kristian.bibliotecaapi.business.response.AutorOutDTO;
import com.kristian.bibliotecaapi.business.response.ObraOutDTO;
import com.kristian.bibliotecaapi.infrastructure.entity.AutorEntity;
import com.kristian.bibliotecaapi.infrastructure.entity.ObraEntity;
import com.kristian.bibliotecaapi.infrastructure.exceptions.ConflictException;
import com.kristian.bibliotecaapi.infrastructure.exceptions.IllegalArgumentException;
import com.kristian.bibliotecaapi.infrastructure.exceptions.ResourceNotFoundException;
import com.kristian.bibliotecaapi.infrastructure.exceptions.UnauthorizedException;
import com.kristian.bibliotecaapi.infrastructure.repository.AutorRepository;
import com.kristian.bibliotecaapi.infrastructure.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AutorServiceTest {

    @InjectMocks
    private AutorService autorService;
    @Mock
    private AutorRepository autorRepository;
    @Mock
    private AutorConverterMapper autorConverterMapper;
    @Mock
    private AutorUpdateConverter autorUpdateConverter;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private Authentication authentication;

    AutorEntity autor;
    ObraEntity obra;
    AutorInDTO autorIn;
    AutorInDTO autorInEsperado;
    AutorOutDTO autorOut;
    AutorOutDTO autorOutEsperado;
    ObraInDTO obraIn;
    ObraOutDTO obraOut;
    LoginRequestDTO loginRequestDTO;

    private LocalDate dataNascimento;
    private LocalDate dataPublicacao;
    private String email;
    private String cpf;

    @BeforeEach
    public void setUp(){
        dataNascimento = LocalDate.of(1990, 1, 1);
        dataPublicacao = LocalDate.of(2020, 1, 1);

        email = "claudin33@gmail.com";
        cpf = "12345678901";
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
        autorInEsperado = AutorInDTOFixture.build(
                "Jubileu", null, "bile@gmail.com",
                null, dataNascimento, null, "12345678901");
        autorOut = AutorOutDTOFixture.build(
                124L,"Claudio", "Masculino",
                email, dataNascimento,
                "Brasil", "12345678901");
        autorOutEsperado = AutorOutDTOFixture.build(124L,
                "Jubileu", "Masculino", "bile@gmail.com",
                dataNascimento, "Brasil", "12345678901");

        obra = ObraEntity.builder()
                .nome("Livro Colaborativo")
                .descricao("Obra criada para testar relacionamento entre múltiplos autores.")
                .dataPublicacao(dataPublicacao)
                .build();

        obraIn = ObraInDTOFixture.build("Livro Colaborativo",
                "Obra criada para testar relacionamento entre múltiplos autores.",
                dataPublicacao);
        obraOut = ObraOutDTOFixture.build(568L, "Livro Colaborativo",
                "Obra criada para testar relacionamento entre múltiplos autores.",
                dataPublicacao);


        loginRequestDTO = LoginRequestDTOFixture.build(email, "123456");
    }

    @Test
    void deveCadastrarAutorComSucesso(){
        when(autorRepository.existsByEmail(anyString()))
                .thenReturn(Boolean.FALSE);
        when(autorRepository.existsByCpf(anyString()))
                .thenReturn(Boolean.FALSE);
        when(passwordEncoder.encode("123456"))
                .thenReturn("senhaCriptografada");
        when(autorConverterMapper.paraEntity(any(AutorInDTO.class)))
                .thenReturn(autor);
        when(autorRepository.save(autor)).thenReturn(autor);
        when(autorConverterMapper.paraDTO(autor)).thenReturn(autorOut);

        AutorOutDTO dto = autorService.salvarAutor(autorIn);

        assertThat(dto)
                .usingRecursiveComparison()
                .isEqualTo(autorOut);

        verify(autorRepository).existsByEmail(email);
        verify(autorRepository).existsByCpf(cpf);
        verify(passwordEncoder).encode("123456");
        verify(autorConverterMapper).paraEntity(autorIn);
        verify(autorRepository).save(autor);
        verify(autorConverterMapper).paraDTO(autor);
        verifyNoMoreInteractions(autorRepository, autorConverterMapper, passwordEncoder);

    }

    @Test
    void naoDeveCadastrarAutorCasoEmailExistente(){
        when(autorRepository.existsByEmail(anyString()))
                .thenReturn(Boolean.TRUE);

        ConflictException e = assertThrows(
                ConflictException.class, () -> autorService.salvarAutor(autorIn));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Email já cadastrado "));
        verify(autorRepository).existsByEmail(email);
        verifyNoMoreInteractions(autorRepository);
    }

    @Test
    void naoDeveCadastrarAutorCasoCpfNullParaAutorBrasileiro(){
        autorIn.setCpf(null);

        when(autorRepository.existsByEmail(anyString()))
                .thenReturn(Boolean.FALSE);

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class, () -> autorService.salvarAutor(autorIn));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("CPF é obrigatório para autores brasileiros."));
        verify(autorRepository).existsByEmail(email);
        verifyNoMoreInteractions(autorRepository);
    }

    @Test
    void naoDeveCadastrarAutorCasoCpfEmBranco(){
        autorIn.setCpf("");

        when(autorRepository.existsByEmail(anyString()))
                .thenReturn(Boolean.FALSE);

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class, () -> autorService.salvarAutor(autorIn));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("CPF é obrigatório para autores brasileiros."));
        verify(autorRepository).existsByEmail(email);
        verifyNoMoreInteractions(autorRepository);
    }

    @Test
    void naoDeveCadastrarAutorCasoCpfInvalido(){
        autorIn.setCpf("123456789");
        when(autorRepository.existsByEmail(anyString()))
                .thenReturn(Boolean.FALSE);

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class, () -> autorService.salvarAutor(autorIn));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("CPF deve possuir 11 caracteres."));
        verify(autorRepository).existsByEmail(email);
        verifyNoMoreInteractions(autorRepository);
    }

    @Test
    void naoDeveCadastrarAutorCasoCpfExistente(){
        when(autorRepository.existsByEmail(anyString()))
                .thenReturn(Boolean.FALSE);
        when(autorRepository.existsByCpf(anyString()))
                .thenReturn(Boolean.TRUE);

        ConflictException e = assertThrows(
                ConflictException.class, () -> autorService.salvarAutor(autorIn));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("CPF ja cadastrado "));
        verify(autorRepository).existsByEmail(email);
        verify(autorRepository).existsByCpf(cpf);
        verifyNoMoreInteractions(autorRepository);
    }

    @Test
    void deveCadastrarAutorCasoPaisOrigemDiferenteBrasilSemCpf(){
        autorIn.setPaisOrigem("Alemanha");
        autorIn.setCpf(null);

        when(autorRepository.existsByEmail(anyString()))
                .thenReturn(Boolean.FALSE);
        when(passwordEncoder.encode("123456"))
                .thenReturn("senhaCriptografada");
        when(autorConverterMapper.paraEntity(any(AutorInDTO.class)))
                .thenReturn(autor);
        when(autorRepository.save(autor)).thenReturn(autor);
        when(autorConverterMapper.paraDTO(autor)).thenReturn(autorOut);

        AutorOutDTO dto = autorService.salvarAutor(autorIn);

        assertThat(dto)
                .usingRecursiveComparison()
                .isEqualTo(autorOut);

        verify(autorRepository).existsByEmail(email);
        verify(autorRepository, never()).existsByCpf(anyString());
        verify(passwordEncoder).encode("123456");
        verify(autorConverterMapper).paraEntity(autorIn);
        verify(autorRepository).save(autor);
        verify(autorConverterMapper).paraDTO(autor);
        verifyNoMoreInteractions(autorRepository, autorConverterMapper, passwordEncoder);
    }

    @Test
    void deveCadastrarAutorCasoPaisOrigemDiferenteBrasilComCpf(){
        autorIn.setPaisOrigem("Alemanha");

        when(autorRepository.existsByEmail(anyString()))
                .thenReturn(Boolean.FALSE);
        when(autorRepository.existsByCpf(anyString()))
                .thenReturn(Boolean.FALSE);
        when(passwordEncoder.encode("123456"))
                .thenReturn("senhaCriptografada");
        when(autorConverterMapper.paraEntity(any(AutorInDTO.class)))
                .thenReturn(autor);
        when(autorRepository.save(autor)).thenReturn(autor);
        when(autorConverterMapper.paraDTO(autor)).thenReturn(autorOut);

        AutorOutDTO dto = autorService.salvarAutor(autorIn);

        assertThat(dto)
                .usingRecursiveComparison()
                .isEqualTo(autorOut);

        verify(autorRepository).existsByEmail(email);
        verify(autorRepository).existsByCpf(cpf);
        verify(passwordEncoder).encode("123456");
        verify(autorConverterMapper).paraEntity(autorIn);
        verify(autorRepository).save(autor);
        verify(autorConverterMapper).paraDTO(autor);
        verifyNoMoreInteractions(autorRepository, autorConverterMapper, passwordEncoder);
    }

    @Test
    void deveAutenticarAutorComSucesso() {
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(authentication);
        when(authentication.getName()).thenReturn(email);
        when(jwtUtil.generateToken(email)).thenReturn("token123");

        String token = autorService.autenticarAutor(loginRequestDTO);

        assertThat(token)
                .isEqualTo("Bearer token123");
        verify(authenticationManager).authenticate(any(Authentication.class));
        verify(authentication).getName();
        verify(jwtUtil).generateToken(email);
        verifyNoMoreInteractions(authenticationManager, jwtUtil, authentication);
    }

    @Test
    void naoDeveAutenticarAutorCasoCredenciaisInvalidas(){

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Erro"));

        UnauthorizedException e = assertThrows(
                UnauthorizedException.class, () -> autorService.autenticarAutor(loginRequestDTO)
        );

        assertThat(e.getMessage())
                .contains("Autor ou senha inválidos");
        verify(authenticationManager).authenticate(any(Authentication.class));
    }

    @Test
    void deveBuscaAutorComSucesso() {
        when(autorRepository.findByObrasId(568L)).thenReturn(List.of(autor));
        when(autorConverterMapper.paraOutDTO(List.of(autor))).thenReturn(List.of(autorOut));

        List<AutorOutDTO> dto = autorService.buscarAutorPorObras(568L);

        assertThat(dto)
                .usingRecursiveComparison()
                .isEqualTo(List.of(autorOut));
        verify(autorRepository).findByObrasId(568L);
        verify(autorConverterMapper).paraOutDTO(List.of(autor));
        verifyNoMoreInteractions(autorRepository, autorConverterMapper);
    }

    @Test
    void deveGerarExcecaoAoBuscarAutorPorObras(){
        when(autorRepository.findByObrasId(568L)).thenReturn(List.of(autor));
        when(autorConverterMapper.paraOutDTO(List.of(autor)))
                .thenThrow(new ResourceNotFoundException("Id não encontrado"));

        ResourceNotFoundException e = assertThrows(
                ResourceNotFoundException.class, () -> autorService.buscarAutorPorObras(568L));

        assertThat(e, notNullValue());
        assertThat(e.getMessage(), is("Id não encontrado"));
        verify(autorRepository).findByObrasId(568L);
        verifyNoMoreInteractions(autorRepository, autorConverterMapper);
    }

    @Test
    void deveAtualizarAutorComSucesso() {
        autor.setId(124L);

        when(jwtUtil.extractUsername("token123"))
                .thenReturn("bile@gmail.com");
        when(autorRepository.findByEmail("bile@gmail.com"))
                .thenReturn(Optional.of(autor));
        when(autorUpdateConverter.updateAutor(autorInEsperado, autor))
                .thenReturn(autor);
        when(autorRepository.save(autor)).thenReturn(autor);
        when(autorConverterMapper.paraDTO(autor)).thenReturn(autorOutEsperado);

        AutorOutDTO dto = autorService.atualizarAutor(
                "Bearer token123", autorInEsperado);

        assertThat(dto)
                .usingRecursiveComparison()
                .isEqualTo(autorOutEsperado);
        verify(jwtUtil).extractUsername("token123");
        verify(passwordEncoder, never()).encode(anyString());
        verify(autorRepository).findByEmail("bile@gmail.com");
        verify(autorUpdateConverter).updateAutor(autorInEsperado, autor);
        verify(autorRepository).save(autor);
        verify(autorConverterMapper).paraDTO(autor);
        verifyNoMoreInteractions(
                autorRepository, passwordEncoder,  autorUpdateConverter, jwtUtil, autorConverterMapper);
    }

    @Test
    void deveDeletarAutorComSucesso() {
        doNothing().when(autorRepository).deleteByEmail(email);

        autorService.deletarAutor(email);

        verify(autorRepository).deleteByEmail(email);
        verifyNoMoreInteractions(autorRepository);
    }
}

package com.kristian.bibliotecaapi.business;

import com.kristian.bibliotecaapi.business.converter.AutorConverterMapper;
import com.kristian.bibliotecaapi.business.converter.AutorUpdateConverter;
import com.kristian.bibliotecaapi.business.request.AutorInDTO;
import com.kristian.bibliotecaapi.business.request.LoginRequestDTO;
import com.kristian.bibliotecaapi.business.response.AutorOutDTO;
import com.kristian.bibliotecaapi.infrastructure.entity.AutorEntity;
import com.kristian.bibliotecaapi.infrastructure.exceptions.ConflictException;
import com.kristian.bibliotecaapi.infrastructure.exceptions.ForbiddenException;
import com.kristian.bibliotecaapi.infrastructure.exceptions.IllegalArgumentException;
import com.kristian.bibliotecaapi.infrastructure.exceptions.ResourceNotFoundException;
import com.kristian.bibliotecaapi.infrastructure.exceptions.UnauthorizedException;
import com.kristian.bibliotecaapi.infrastructure.repository.AutorRepository;
import com.kristian.bibliotecaapi.infrastructure.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AutorService {

    private final AutorRepository repository;
    private final AutorConverterMapper converterMapper;
    private final AutorUpdateConverter updateConverter;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private static final String ERROR_PREFIX = "Email não encontrado ";

    public AutorOutDTO salvarAutor(AutorInDTO autorInDTO) {
        emailExiste(autorInDTO.getEmail());
        if (autorInDTO.getPaisOrigem().equalsIgnoreCase("Brasil")) {

            if (autorInDTO.getCpf() == null || autorInDTO.getCpf().isBlank()) {
                throw new IllegalArgumentException("CPF é obrigatório para autores brasileiros.");
            }

            if (autorInDTO.getCpf().length() != 11) {
                throw new IllegalArgumentException("CPF deve possuir 11 caracteres.");
            }
        }
        if (autorInDTO.getCpf() != null && !autorInDTO.getCpf().isBlank()) {
            cpfExiste(autorInDTO.getCpf());
        }
        autorInDTO.setSenha(passwordEncoder.encode(autorInDTO.getSenha()));
        AutorEntity entity = converterMapper.paraEntity(autorInDTO);
        return converterMapper.paraDTO(repository.save(entity));
    }

    public String autenticarAutor(LoginRequestDTO loginRequestDTO) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequestDTO.getEmail(),loginRequestDTO.getSenha())
            );
            return "Bearer "+jwtUtil.generateToken(authentication.getName());
        } catch (BadCredentialsException | UsernameNotFoundException | AuthorizationDeniedException e) {
            throw new UnauthorizedException("Autor ou senha inválidos: ",e.getCause());
        }
    }

    public void emailExiste(String email) {
        try{
            boolean existe = repository.existsByEmail(email);
            if (existe){
            throw new ConflictException("Email já cadastrado " + email);
            }
        } catch (ConflictException e){
            throw new ConflictException("Email já cadastrado "+ e.getMessage());
        }
    }

    public void cpfExiste(String cpf) {
        try{
            boolean existe = repository.existsByCpf(cpf);
            if (existe){
                throw new ConflictException("CPF ja cadastrado " + cpf);
            }
        } catch (ConflictException e){
            throw new ConflictException("CPF já cadastrado " + e.getMessage());
        }
    }

    public boolean verificarEmailExistente(String email) {
        return repository.existsByEmail(email);
    }

    public List<AutorOutDTO> buscarAutorPorObras(Long id) {
        try {
            List<AutorEntity> entity = repository.findByObrasId(id);
            return converterMapper.paraOutDTO(entity);
        } catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException("Id não encontrado: " + id);
        }

    }

    public AutorOutDTO atualizarAutor(String token, AutorInDTO autorInDTO) {
        try {
            String email = jwtUtil.extractUsername(token.substring(7));
            autorInDTO.setSenha(autorInDTO.getSenha() !=null ? passwordEncoder.encode(autorInDTO.getSenha()) : null);
            AutorEntity entity = repository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException(ERROR_PREFIX + email));
            updateConverter.updateAutore(autorInDTO, entity);

            return converterMapper.paraDTO(repository.save(entity));
        } catch (ForbiddenException e) {
            throw new ForbiddenException(e.getMessage());
        }

    }

    public void deletarAutor(String email) {
        repository.deleteByEmail(email);
    }
}

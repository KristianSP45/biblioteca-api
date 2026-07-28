package com.kristian.bibliotecaapi.business;

import com.kristian.bibliotecaapi.business.converter.ObraConverterMapper;
import com.kristian.bibliotecaapi.business.converter.ObraUpdateConverter;
import com.kristian.bibliotecaapi.business.request.ObraInDTO;
import com.kristian.bibliotecaapi.business.response.ObraOutDTO;
import com.kristian.bibliotecaapi.infrastructure.entity.AutorEntity;
import com.kristian.bibliotecaapi.infrastructure.entity.ObraEntity;
import com.kristian.bibliotecaapi.infrastructure.exceptions.ResourceNotFoundException;
import com.kristian.bibliotecaapi.infrastructure.repository.AutorRepository;
import com.kristian.bibliotecaapi.infrastructure.repository.ObraRepository;
import com.kristian.bibliotecaapi.infrastructure.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ObraService {

    private final JwtUtil jwtUtil;
    private static final String ERROR_ID = "ID não encontrado";

    private final AutorRepository autorRepository;

    private final ObraRepository repository;
    private final ObraConverterMapper converterMapper;
    private final ObraUpdateConverter updateConverter;

    public ObraOutDTO salvarObra(String token, ObraInDTO obraInDTO) {
        String email = jwtUtil.extractUsername(token.substring(7));
        AutorEntity autor = autorRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Autor não encontrado."));

        ObraEntity obra = converterMapper.paraEntity(obraInDTO);
        obra.getAutores().add(autor);
        ObraEntity entity = repository.save(obra);
        return converterMapper.paraDTO(entity);
    }

    public List<ObraOutDTO> buscarObraPorAutor(Long id) {
        try {
            List<ObraEntity> entity = repository.findByAutoresId(id);
            return converterMapper.paraOutDTO(entity);
        } catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException(ERROR_ID);
        }

    }

    public ObraOutDTO atualizarObra(Long id, ObraInDTO obraInDTO) {
        ObraEntity obraEntity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ERROR_ID));

        updateConverter.updateObra(obraInDTO, obraEntity);
        ObraEntity entity = repository.save(obraEntity);
        return converterMapper.paraDTO(entity);
    }

    public void adicionarAutorEmObra(Long obraId, Long autorId) throws Exception {
            ObraEntity obra = repository.findById(obraId)
                    .orElseThrow(() -> new ResourceNotFoundException(ERROR_ID));
            AutorEntity autor = autorRepository.findById(autorId)
                    .orElseThrow(() -> new ResourceNotFoundException("Autor não encontrado."));

            obra.getAutores().add(autor);
            repository.save(obra);
    }

    public void deletarObra(Long id) {
        repository.deleteById(id);
    }
}

package com.kristian.bibliotecaapi.controller;

import com.kristian.bibliotecaapi.business.ObraService;
import com.kristian.bibliotecaapi.business.request.ObraInDTO;
import com.kristian.bibliotecaapi.business.response.ObraOutDTO;
import com.kristian.bibliotecaapi.infrastructure.security.SecurityConfig;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/obras")
@Tag(name = "Obras", description = "Responsavel por Obras")
@SecurityRequirement(name = SecurityConfig.SECURITY_SCHEME)
public class ObraController {

    private final ObraService service;

    @PostMapping()
    public ResponseEntity<ObraOutDTO> salvarObra(@Valid @RequestHeader("Authorization") String token, @RequestBody ObraInDTO obrasInDTO) {
        return ResponseEntity.ok(service.salvarObra(token, obrasInDTO));
    }

    @GetMapping()
    public ResponseEntity<List<ObraOutDTO>> buscarObraPorAutores(@RequestParam("id") Long id) {
        return ResponseEntity.ok(service.buscarObraPorAutor(id));
    }

    @PutMapping()
    public ResponseEntity<ObraOutDTO> atualizarObra(@RequestParam("id") Long id,@RequestBody ObraInDTO obrasInDTO) {
        return ResponseEntity.ok(service.atualizarObra(id, obrasInDTO));
    }

    @PatchMapping("/{obraId}/autores/{autorId}")
    public ResponseEntity<Void> adicionarAutorEmObra(
            @PathVariable Long obraId,
            @PathVariable Long autorId
    ) throws Exception {
        service.adicionarAutorEmObra(obraId, autorId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarObra(@PathVariable("id") Long id) {
        service.deletarObra(id);
        return ResponseEntity.ok().build();
    }
}

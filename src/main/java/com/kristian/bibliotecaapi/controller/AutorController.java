package com.kristian.bibliotecaapi.controller;

import com.kristian.bibliotecaapi.business.AutorService;
import com.kristian.bibliotecaapi.business.request.AutorInDTO;
import com.kristian.bibliotecaapi.business.request.LoginRequestDTO;
import com.kristian.bibliotecaapi.business.response.AutorOutDTO;
import com.kristian.bibliotecaapi.infrastructure.security.SecurityConfig;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/autores")
@RequiredArgsConstructor
@Tag(name = "Autores", description = "Responsavel por autores")
@SecurityRequirement(name = SecurityConfig.SECURITY_SCHEME)
public class AutorController {

    private final AutorService service;

    @PostMapping()
    public ResponseEntity<AutorOutDTO> saveAutor(@Valid @RequestBody AutorInDTO autorInDTO) {
        return ResponseEntity.ok(service.salvarAutor(autorInDTO));
    }

    @PostMapping("/login")
    public ResponseEntity<String> loginAutor(@RequestBody LoginRequestDTO loginRequestDTO) {
        return ResponseEntity.ok(service.autenticarAutor(loginRequestDTO));
    }

    @GetMapping()
    public ResponseEntity<List<AutorOutDTO>> buscarAutorPorObras(@RequestParam Long id) {
        return ResponseEntity.ok(service.buscarAutorPorObras(id));
    }

    @PutMapping()
    public ResponseEntity<AutorOutDTO> updateAutor(@RequestHeader("Authorization") String token, @RequestBody AutorInDTO autorInDTO) {
        return ResponseEntity.ok(service.atualizarAutor(token, autorInDTO));
    }

    @DeleteMapping("/{email}")
    public ResponseEntity<Void> deletarAutor(@PathVariable("email") String email) {
        service.deletarAutor(email);
        return ResponseEntity.ok().build();
    }
}

package com.kristian.bibliotecaapi.infrastructure.security;

import com.kristian.bibliotecaapi.infrastructure.entity.AutorEntity;
import com.kristian.bibliotecaapi.infrastructure.repository.AutorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private AutorRepository repository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AutorEntity autorEntity = repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + email));

        return org.springframework.security.core.userdetails.User
                .withUsername(autorEntity.getEmail())
                .password(autorEntity.getSenha())
                .build();
    }
}

package com.kristian.bibliotecaapi.infrastructure.repository;

import com.kristian.bibliotecaapi.infrastructure.entity.AutorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface AutorRepository extends JpaRepository<AutorEntity, Long> {

    boolean existsByEmail(String email);

    boolean existsByCpf(String cpf);

    Optional<AutorEntity> findByEmail(String email);

    List<AutorEntity> findByObrasId(Long obraId);

    @Transactional
    void deleteByEmail(String email);
}

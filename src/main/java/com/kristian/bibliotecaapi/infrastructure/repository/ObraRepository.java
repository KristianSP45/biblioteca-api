package com.kristian.bibliotecaapi.infrastructure.repository;

import com.kristian.bibliotecaapi.infrastructure.entity.ObraEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ObraRepository extends JpaRepository<ObraEntity, Long> {

    ObraEntity save(ObraEntity entity);

    List<ObraEntity> findByAutoresId(Long autorId);

    @Transactional
    void deleteById(Long id);
}

package com.financas.repository;

import com.financas.entity.Categoria;
import com.financas.enums.TipoCategoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    List<Categoria> findByTipo(TipoCategoria tipo);

    Optional<Categoria> findByNomeIgnoreCase(String nome);

    @Query("SELECT c FROM Categoria c WHERE UPPER(c.nome) LIKE UPPER(CONCAT('%', :nome, '%'))")
    List<Categoria> findByNomeContainingIgnoreCase(@Param("nome") String nome);

    @Query("SELECT c FROM Categoria c ORDER BY c.nome ASC")
    List<Categoria> findAllOrderByNome();
}
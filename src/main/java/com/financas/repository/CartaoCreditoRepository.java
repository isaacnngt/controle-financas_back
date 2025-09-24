package com.financas.repository;

import com.financas.entity.CartaoCredito;
import com.financas.enums.BandeiraCartao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartaoCreditoRepository extends JpaRepository<CartaoCredito, Long> {

    List<CartaoCredito> findByAtivoTrue();

    List<CartaoCredito> findByBandeira(BandeiraCartao bandeira);

    List<CartaoCredito> findByAtivoTrueOrderByNomeAsc();

    Optional<CartaoCredito> findByNomeIgnoreCase(String nome);

    @Query("SELECT c FROM CartaoCredito c WHERE UPPER(c.nome) LIKE UPPER(CONCAT('%', :nome, '%'))")
    List<CartaoCredito> findByNomeContainingIgnoreCase(@Param("nome") String nome);

    @Query("SELECT c FROM CartaoCredito c WHERE c.finalCartao = :finalCartao AND c.ativo = true")
    List<CartaoCredito> findByFinalCartaoAndAtivoTrue(@Param("finalCartao") String finalCartao);

    @Query("SELECT c FROM CartaoCredito c WHERE c.diaVencimento = :diaVencimento AND c.ativo = true")
    List<CartaoCredito> findByDiaVencimentoAndAtivoTrue(@Param("diaVencimento") Integer diaVencimento);

    @Query("SELECT c FROM CartaoCredito c LEFT JOIN FETCH c.categoria WHERE c.idCartao = :id")
    Optional<CartaoCredito> findByIdWithCategoria(@Param("id") Long id);

    @Query("SELECT c FROM CartaoCredito c LEFT JOIN FETCH c.categoria ORDER BY c.nome ASC")
    List<CartaoCredito> findAllWithCategoriaOrderByNome();

    @Query("SELECT c FROM CartaoCredito c WHERE c.categoria.idCategoria = :categoriaId")
    List<CartaoCredito> findByCategoriaId(@Param("categoriaId") Long categoriaId);

    @Query("SELECT COUNT(c) FROM CartaoCredito c WHERE c.ativo = true")
    Long countByAtivoTrue();
}
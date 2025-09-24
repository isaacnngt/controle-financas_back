package com.financas.repository;

import com.financas.entity.ContaFixa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ContaFixaRepository extends JpaRepository<ContaFixa, Long> {

    List<ContaFixa> findByRecorrenteTrue();

    List<ContaFixa> findByRecorrenteTrueOrderByNomeAsc();

    Optional<ContaFixa> findByNomeIgnoreCase(String nome);

    @Query("SELECT c FROM ContaFixa c WHERE UPPER(c.nome) LIKE UPPER(CONCAT('%', :nome, '%'))")
    List<ContaFixa> findByNomeContainingIgnoreCase(@Param("nome") String nome);

    @Query("SELECT c FROM ContaFixa c WHERE c.diaVencimento = :diaVencimento AND c.recorrente = true")
    List<ContaFixa> findByDiaVencimentoAndRecorrenteTrue(@Param("diaVencimento") Integer diaVencimento);

    @Query("SELECT c FROM ContaFixa c WHERE c.diaVencimento BETWEEN :diaInicio AND :diaFim AND c.recorrente = true")
    List<ContaFixa> findByDiaVencimentoBetweenAndRecorrenteTrue(@Param("diaInicio") Integer diaInicio, @Param("diaFim") Integer diaFim);

    @Query("SELECT c FROM ContaFixa c LEFT JOIN FETCH c.categoria WHERE c.idContaFixa = :id")
    Optional<ContaFixa> findByIdWithCategoria(@Param("id") Long id);

    @Query("SELECT c FROM ContaFixa c LEFT JOIN FETCH c.categoria ORDER BY c.nome ASC")
    List<ContaFixa> findAllWithCategoriaOrderByNome();

    @Query("SELECT c FROM ContaFixa c WHERE c.categoria.idCategoria = :categoriaId")
    List<ContaFixa> findByCategoriaId(@Param("categoriaId") Long categoriaId);

    @Query("SELECT c FROM ContaFixa c WHERE c.recorrente = true ORDER BY c.diaVencimento ASC, c.nome ASC")
    List<ContaFixa> findContasRecorrentesOrderByVencimento();

    @Query("SELECT SUM(c.valorEstimado) FROM ContaFixa c WHERE c.recorrente = true")
    BigDecimal somarValorEstimadoContasRecorrentes();

    @Query("SELECT COUNT(c) FROM ContaFixa c WHERE c.recorrente = true")
    Long countByRecorrenteTrue();

    @Query("SELECT c FROM ContaFixa c WHERE c.valorEstimado BETWEEN :valorMinimo AND :valorMaximo AND c.recorrente = true")
    List<ContaFixa> findByValorEstimadoBetweenAndRecorrenteTrue(
            @Param("valorMinimo") BigDecimal valorMinimo,
            @Param("valorMaximo") BigDecimal valorMaximo);

    @Query("SELECT c FROM ContaFixa c WHERE c.valorEstimado >= :valor AND c.recorrente = true ORDER BY c.valorEstimado DESC")
    List<ContaFixa> findByValorEstimadoGreaterThanEqualAndRecorrenteTrue(@Param("valor") BigDecimal valor);

    @Query("SELECT c FROM ContaFixa c WHERE c.recorrente = true AND c.categoria.tipo = 'DESPESA' ORDER BY c.valorEstimado DESC")
    List<ContaFixa> findContasRecorrentesDespesaOrderByValor();
}
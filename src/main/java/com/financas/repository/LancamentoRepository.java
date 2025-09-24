package com.financas.repository;

import com.financas.entity.Lancamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LancamentoRepository extends JpaRepository<Lancamento, Long> {

    // ============= QUERIES PRINCIPAIS SOLICITADAS =============

    /**
     * Buscar todos os lançamentos de um mês específico
     */
    @Query("SELECT l FROM Lancamento l LEFT JOIN FETCH l.categoria LEFT JOIN FETCH l.cartaoCredito LEFT JOIN FETCH l.contaFixa " +
            "WHERE l.mesAno = :mesAno ORDER BY l.dtVencimento ASC, l.dtLancamento ASC")
    List<Lancamento> findByMesAnoWithDetails(@Param("mesAno") String mesAno);

    /**
     * Calcular dívida total de um mês (valor total - valor pago dos não pagos)
     */
    @Query("SELECT COALESCE(SUM(l.valorTotal - COALESCE(l.valorPago, 0)), 0) FROM Lancamento l " +
            "WHERE l.mesAno = :mesAno AND l.pago = false")
    BigDecimal calcularDividaTotalMes(@Param("mesAno") String mesAno);

    /**
     * Listar todos os lançamentos pagos de um mês
     */
    @Query("SELECT l FROM Lancamento l LEFT JOIN FETCH l.categoria LEFT JOIN FETCH l.cartaoCredito LEFT JOIN FETCH l.contaFixa " +
            "WHERE l.mesAno = :mesAno AND l.pago = true ORDER BY l.dtLancamento ASC")
    List<Lancamento> findPagosByMesAno(@Param("mesAno") String mesAno);

    // ============= QUERIES COMPLEMENTARES =============

    /**
     * Listar lançamentos pendentes de um mês
     */
    @Query("SELECT l FROM Lancamento l LEFT JOIN FETCH l.categoria LEFT JOIN FETCH l.cartaoCredito LEFT JOIN FETCH l.contaFixa " +
            "WHERE l.mesAno = :mesAno AND l.pago = false ORDER BY l.dtVencimento ASC")
    List<Lancamento> findPendentesByMesAno(@Param("mesAno") String mesAno);

    /**
     * Calcular valor total pago em um mês
     */
    @Query("SELECT COALESCE(SUM(l.valorPago), 0) FROM Lancamento l " +
            "WHERE l.mesAno = :mesAno AND l.pago = true")
    BigDecimal calcularTotalPagoMes(@Param("mesAno") String mesAno);

    /**
     * Calcular valor total de lançamentos em um mês
     */
    @Query("SELECT COALESCE(SUM(l.valorTotal), 0) FROM Lancamento l WHERE l.mesAno = :mesAno")
    BigDecimal calcularValorTotalMes(@Param("mesAno") String mesAno);

    /**
     * Contar lançamentos por status de pagamento
     */
    @Query("SELECT COUNT(l) FROM Lancamento l WHERE l.mesAno = :mesAno AND l.pago = :pago")
    Long countByMesAnoAndPago(@Param("mesAno") String mesAno, @Param("pago") Boolean pago);

    /**
     * Resumo por categoria em um mês específico
     */
    @Query("SELECT l.categoria.nome, l.categoria.tipo, COUNT(l), " +
            "SUM(l.valorTotal), SUM(CASE WHEN l.pago = true THEN l.valorPago ELSE 0 END), " +
            "SUM(CASE WHEN l.pago = false THEN l.valorTotal - COALESCE(l.valorPago, 0) ELSE 0 END) " +
            "FROM Lancamento l WHERE l.mesAno = :mesAno GROUP BY l.categoria.idCategoria, l.categoria.nome, l.categoria.tipo")
    List<Object[]> resumoPorCategoriaMes(@Param("mesAno") String mesAno);

    // ============= QUERIES POR CARTÃO E CONTA FIXA =============

    /**
     * Lançamentos por cartão em um mês
     */
    @Query("SELECT l FROM Lancamento l LEFT JOIN FETCH l.categoria LEFT JOIN FETCH l.cartaoCredito " +
            "WHERE l.mesAno = :mesAno AND l.cartaoCredito.idCartao = :idCartao ORDER BY l.dtLancamento ASC")
    List<Lancamento> findByMesAnoAndCartao(@Param("mesAno") String mesAno, @Param("idCartao") Long idCartao);

    /**
     * Lançamentos por conta fixa em um mês
     */
    @Query("SELECT l FROM Lancamento l LEFT JOIN FETCH l.categoria LEFT JOIN FETCH l.contaFixa " +
            "WHERE l.mesAno = :mesAno AND l.contaFixa.idContaFixa = :idContaFixa ORDER BY l.dtLancamento ASC")
    List<Lancamento> findByMesAnoAndContaFixa(@Param("mesAno") String mesAno, @Param("idContaFixa") Long idContaFixa);

    /**
     * Total gasto por cartão em um mês
     */
    @Query("SELECT COALESCE(SUM(l.valorTotal), 0) FROM Lancamento l " +
            "WHERE l.mesAno = :mesAno AND l.cartaoCredito.idCartao = :idCartao")
    BigDecimal totalGastoPorCartaoMes(@Param("mesAno") String mesAno, @Param("idCartao") Long idCartao);

    // ============= QUERIES POR PERÍODO =============

    /**
     * Lançamentos por período de datas
     */
    @Query("SELECT l FROM Lancamento l LEFT JOIN FETCH l.categoria LEFT JOIN FETCH l.cartaoCredito LEFT JOIN FETCH l.contaFixa " +
            "WHERE l.dtLancamento BETWEEN :dataInicio AND :dataFim ORDER BY l.dtLancamento ASC")
    List<Lancamento> findByPeriodo(@Param("dataInicio") LocalDate dataInicio, @Param("dataFim") LocalDate dataFim);

    /**
     * Lançamentos que vencem hoje
     */
    @Query("SELECT l FROM Lancamento l LEFT JOIN FETCH l.categoria LEFT JOIN FETCH l.cartaoCredito LEFT JOIN FETCH l.contaFixa " +
            "WHERE l.dtVencimento = :hoje AND l.pago = false ORDER BY l.valorTotal DESC")
    List<Lancamento> findVencendoHoje(@Param("hoje") LocalDate hoje);

    /**
     * Lançamentos vencidos (não pagos)
     */
    @Query("SELECT l FROM Lancamento l LEFT JOIN FETCH l.categoria LEFT JOIN FETCH l.cartaoCredito LEFT JOIN FETCH l.contaFixa " +
            "WHERE l.dtVencimento < :hoje AND l.pago = false ORDER BY l.dtVencimento ASC")
    List<Lancamento> findVencidos(@Param("hoje") LocalDate hoje);

    // ============= QUERIES ESTATÍSTICAS =============

    /**
     * Meses/anos disponíveis
     */
    @Query("SELECT DISTINCT l.mesAno FROM Lancamento l ORDER BY l.mesAno DESC")
    List<String> findDistinctMesAno();

    /**
     * Top categorias por valor em um mês
     */
    @Query("SELECT l.categoria.nome, SUM(l.valorTotal) FROM Lancamento l " +
            "WHERE l.mesAno = :mesAno GROUP BY l.categoria.idCategoria, l.categoria.nome " +
            "ORDER BY SUM(l.valorTotal) DESC")
    List<Object[]> topCategoriasPorValor(@Param("mesAno") String mesAno);

    /**
     * Buscar por ID com todos os relacionamentos
     */
    @Query("SELECT l FROM Lancamento l LEFT JOIN FETCH l.categoria LEFT JOIN FETCH l.cartaoCredito LEFT JOIN FETCH l.contaFixa " +
            "WHERE l.idLancamento = :id")
    Optional<Lancamento> findByIdWithDetails(@Param("id") Long id);

    /**
     * Buscar por descrição
     */
    @Query("SELECT l FROM Lancamento l LEFT JOIN FETCH l.categoria LEFT JOIN FETCH l.cartaoCredito LEFT JOIN FETCH l.contaFixa " +
            "WHERE UPPER(l.descricao) LIKE UPPER(CONCAT('%', :descricao, '%')) ORDER BY l.dtLancamento DESC")
    List<Lancamento> findByDescricaoContaining(@Param("descricao") String descricao);

    /**
     * Lançamentos por categoria em um mês
     */
    @Query("SELECT l FROM Lancamento l LEFT JOIN FETCH l.categoria LEFT JOIN FETCH l.cartaoCredito LEFT JOIN FETCH l.contaFixa " +
            "WHERE l.mesAno = :mesAno AND l.categoria.idCategoria = :categoriaId ORDER BY l.dtLancamento DESC")
    List<Lancamento> findByMesAnoAndCategoria(@Param("mesAno") String mesAno, @Param("categoriaId") Long categoriaId);
}
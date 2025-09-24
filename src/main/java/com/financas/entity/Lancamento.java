package com.financas.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "lancamento_tb")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lancamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lancamento")
    private Long idLancamento;

    @Column(name = "mes_ano", length = 10)
    private String mesAno;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria", referencedColumnName = "id_categoria")
    private Categoria categoria;

    @Column(name = "descricao", length = 80)
    private String descricao;

    @Column(name = "dt_lancamento")
    private LocalDate dtLancamento;

    @Column(name = "dt_vencimento")
    private LocalDate dtVencimento;

    @Builder.Default
    @Column(name = "pago")
    private Boolean pago = false;

    @Column(name = "valor_total", precision = 15, scale = 2)
    private BigDecimal valorTotal;

    @Column(name = "valor_pago", precision = 15, scale = 2)
    private BigDecimal valorPago;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cartao", referencedColumnName = "id_cartao")
    private CartaoCredito cartaoCredito;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_conta_fixa", referencedColumnName = "id_conta_fixa")
    private ContaFixa contaFixa;

    @CreationTimestamp
    @Column(name = "dt_inclusao", nullable = false)
    private LocalDate dtInclusao;

    @UpdateTimestamp
    @Column(name = "dt_alteracao")
    private LocalDate dtAlteracao;
}
package com.financas.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "conta_fixa_tb")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContaFixa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_conta_fixa")
    private Long idContaFixa;

    @Column(name = "nome", length = 100, nullable = false)
    private String nome;

    @Column(name = "valor_estimado", precision = 15, scale = 2)
    private BigDecimal valorEstimado;

    @Min(1)
    @Max(31)
    @Column(name = "dia_vencimento")
    private Integer diaVencimento;

    @Builder.Default
    @Column(name = "recorrente")
    private Boolean recorrente = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria", referencedColumnName = "id_categoria")
    private Categoria categoria;

    @CreationTimestamp
    @Column(name = "dt_inclusao", nullable = false)
    private LocalDate dtInclusao;

    @UpdateTimestamp
    @Column(name = "dt_alteracao")
    private LocalDate dtAlteracao;
}
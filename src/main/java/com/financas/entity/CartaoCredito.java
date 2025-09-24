package com.financas.entity;

import com.financas.enums.BandeiraCartao;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "cartao_credito_tb")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartaoCredito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cartao")
    private Long idCartao;

    @Column(name = "nome", length = 100, nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(name = "bandeira", length = 20)
    private BandeiraCartao bandeira;

    @Column(name = "limite_total", precision = 15, scale = 2)
    private BigDecimal limiteTotal;

    @Min(1)
    @Max(31)
    @Column(name = "dia_vencimento")
    private Integer diaVencimento;

    @Min(1)
    @Max(31)
    @Column(name = "melhor_dia_compra")
    private Integer melhorDiaCompra;

    @Column(name = "final_cartao", length = 4)
    private String finalCartao;

    @Builder.Default
    @Column(name = "ativo")
    private Boolean ativo = true;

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
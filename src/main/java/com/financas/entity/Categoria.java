package com.financas.entity;

import com.financas.enums.TipoCategoria;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;

@Entity
@Table(name = "categoria_tb")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria")
    private Long idCategoria;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", length = 10, nullable = false)
    private TipoCategoria tipo;

    @Column(name = "nome", length = 100, nullable = false)
    private String nome;

    @CreationTimestamp
    @Column(name = "dt_inclusao", nullable = false)
    private LocalDate dtInclusao;

    @UpdateTimestamp
    @Column(name = "dt_alteracao")
    private LocalDate dtAlteracao;
}
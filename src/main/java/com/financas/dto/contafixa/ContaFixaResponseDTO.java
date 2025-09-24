package com.financas.dto.contafixa;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados de uma conta fixa")
public class ContaFixaResponseDTO {

    @Schema(description = "ID da conta fixa", example = "1")
    private Long idContaFixa;

    @Schema(description = "Nome da conta fixa", example = "Energia Elétrica")
    private String nome;

    @Schema(description = "Valor estimado da conta", example = "150.00")
    private BigDecimal valorEstimado;

    @Schema(description = "Dia de vencimento da conta", example = "10")
    private Integer diaVencimento;

    @Schema(description = "Se a conta é recorrente mensalmente", example = "true")
    private Boolean recorrente;

    @Schema(description = "Categoria da conta fixa")
    private CategoriaSimplificadaDTO categoria;

    @Schema(description = "Data de inclusão", example = "2024-01-15")
    private LocalDate dtInclusao;

    @Schema(description = "Data de alteração", example = "2024-01-15")
    private LocalDate dtAlteracao;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Dados simplificados da categoria")
    public static class CategoriaSimplificadaDTO {
        @Schema(description = "ID da categoria", example = "1")
        private Long idCategoria;

        @Schema(description = "Nome da categoria", example = "Contas Básicas")
        private String nome;

        @Schema(description = "Tipo da categoria", example = "DESPESA")
        private String tipo;
    }
}
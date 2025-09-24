package com.financas.dto.cartao;

import com.financas.enums.BandeiraCartao;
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
@Schema(description = "Dados de um cartão de crédito")
public class CartaoCreditoResponseDTO {

    @Schema(description = "ID do cartão", example = "1")
    private Long idCartao;

    @Schema(description = "Nome do cartão", example = "Nubank Ultravioleta")
    private String nome;

    @Schema(description = "Bandeira do cartão", example = "MASTERCARD")
    private BandeiraCartao bandeira;

    @Schema(description = "Limite total do cartão", example = "5000.00")
    private BigDecimal limiteTotal;

    @Schema(description = "Dia de vencimento da fatura", example = "10")
    private Integer diaVencimento;

    @Schema(description = "Melhor dia para fazer compras", example = "11")
    private Integer melhorDiaCompra;

    @Schema(description = "Últimos 4 dígitos do cartão", example = "1234")
    private String finalCartao;

    @Schema(description = "Se o cartão está ativo", example = "true")
    private Boolean ativo;

    @Schema(description = "Categoria do cartão")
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

        @Schema(description = "Nome da categoria", example = "Cartão de Crédito")
        private String nome;

        @Schema(description = "Tipo da categoria", example = "DESPESA")
        private String tipo;
    }
}
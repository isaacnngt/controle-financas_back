package com.financas.dto.lancamento;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados de um lançamento")
public class LancamentoResponseDTO {

    @Schema(description = "ID do lançamento", example = "1")
    private Long idLancamento;

    @Schema(description = "Mês e ano do lançamento", example = "09/2024")
    private String mesAno;

    @Schema(description = "Categoria do lançamento")
    private CategoriaSimplificadaDTO categoria;

    @Schema(description = "Descrição do lançamento", example = "Compra no supermercado")
    private String descricao;

    @Schema(description = "Data do lançamento", example = "2024-09-15")
    private LocalDate dtLancamento;

    @Schema(description = "Data de vencimento", example = "2024-09-20")
    private LocalDate dtVencimento;

    @Schema(description = "Se o lançamento foi pago", example = "false")
    private Boolean pago;

    @Schema(description = "Valor total do lançamento", example = "150.00")
    private BigDecimal valorTotal;

    @Schema(description = "Valor pago", example = "0.00")
    private BigDecimal valorPago;

    @Schema(description = "Valor pendente (total - pago)", example = "150.00")
    private BigDecimal valorPendente;

    @Schema(description = "Cartão de crédito (se aplicável)")
    private CartaoSimplificadoDTO cartaoCredito;

    @Schema(description = "Conta fixa (se aplicável)")
    private ContaFixaSimplificadaDTO contaFixa;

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

        @Schema(description = "Nome da categoria", example = "Alimentação")
        private String nome;

        @Schema(description = "Tipo da categoria", example = "DESPESA")
        private String tipo;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Dados simplificados do cartão de crédito")
    public static class CartaoSimplificadoDTO {
        @Schema(description = "ID do cartão", example = "1")
        private Long idCartao;

        @Schema(description = "Nome do cartão", example = "Nubank")
        private String nome;

        @Schema(description = "Final do cartão", example = "1234")
        private String finalCartao;

        @Schema(description = "Bandeira do cartão", example = "MASTERCARD")
        private String bandeira;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Dados simplificados da conta fixa")
    public static class ContaFixaSimplificadaDTO {
        @Schema(description = "ID da conta fixa", example = "1")
        private Long idContaFixa;

        @Schema(description = "Nome da conta", example = "Energia Elétrica")
        private String nome;

        @Schema(description = "Dia de vencimento", example = "10")
        private Integer diaVencimento;
    }
}
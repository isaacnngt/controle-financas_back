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
@Schema(description = "Resumo financeiro mensal")
public class ResumoMensalDTO {

    @Schema(description = "Mês/Ano de referência", example = "09/2024")
    private String mesAno;

    @Schema(description = "Quantidade total de lançamentos", example = "25")
    private Integer totalLancamentos;

    @Schema(description = "Quantidade de lançamentos pagos", example = "15")
    private Integer lancamentosPagos;

    @Schema(description = "Quantidade de lançamentos pendentes", example = "10")
    private Integer lancamentosPendentes;

    @Schema(description = "Valor total dos lançamentos", example = "2500.00")
    private BigDecimal valorTotal;

    @Schema(description = "Valor total pago", example = "1800.00")
    private BigDecimal valorPago;

    @Schema(description = "Dívida total pendente", example = "700.00")
    private BigDecimal dividaTotal;

    @Schema(description = "Percentual pago do mês", example = "72.0")
    private Double percentualPago;

    @Schema(description = "Resumo por categoria")
    private List<ResumoCategoria> resumoPorCategoria;

    @Schema(description = "Lista dos lançamentos")
    private List<LancamentoResponseDTO> lancamentos;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Resumo por categoria")
    public static class ResumoCategoria {
        @Schema(description = "Nome da categoria", example = "Alimentação")
        private String nomeCategoria;

        @Schema(description = "Tipo da categoria", example = "DESPESA")
        private String tipoCategoria;

        @Schema(description = "Quantidade de lançamentos", example = "5")
        private Integer quantidade;

        @Schema(description = "Valor total da categoria", example = "450.00")
        private BigDecimal valorTotal;

        @Schema(description = "Valor pago da categoria", example = "300.00")
        private BigDecimal valorPago;

        @Schema(description = "Valor pendente da categoria", example = "150.00")
        private BigDecimal valorPendente;
    }
}
package com.financas.dto.contafixa;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Resumo das contas fixas para o mês")
public class ContaFixaResumoDTO {

    @Schema(description = "Mês/Ano de referência", example = "01/2024")
    private String mesAno;

    @Schema(description = "Quantidade de contas fixas ativas", example = "8")
    private Integer quantidadeContasAtivas;

    @Schema(description = "Valor total estimado das contas", example = "1250.00")
    private BigDecimal valorTotalEstimado;

    @Schema(description = "Quantidade de contas que vencem no mês", example = "8")
    private Integer contasVencendoMes;

    @Schema(description = "Lista das contas fixas")
    private List<ContaFixaResponseDTO> contas;
}
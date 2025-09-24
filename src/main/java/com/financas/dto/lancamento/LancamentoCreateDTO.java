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

// DTO para criar lançamento
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados para criar um novo lançamento")
public class LancamentoCreateDTO {

    @NotBlank(message = "O mês/ano é obrigatório")
    @Pattern(regexp = "^(0[1-9]|1[0-2])/\\d{4}$", message = "Formato de mês/ano inválido. Use MM/yyyy")
    @Schema(description = "Mês e ano do lançamento", example = "09/2024")
    private String mesAno;

    @NotNull(message = "A categoria é obrigatória")
    @Schema(description = "ID da categoria", example = "1")
    private Long idCategoria;

    @NotBlank(message = "A descrição é obrigatória")
    @Size(max = 80, message = "A descrição deve ter no máximo 80 caracteres")
    @Schema(description = "Descrição do lançamento", example = "Compra no supermercado")
    private String descricao;

    @NotNull(message = "A data de lançamento é obrigatória")
    @Schema(description = "Data do lançamento", example = "2024-09-15")
    private LocalDate dtLancamento;

    @Schema(description = "Data de vencimento", example = "2024-09-20")
    private LocalDate dtVencimento;

    @Schema(description = "Se o lançamento foi pago", example = "false")
    private Boolean pago = false;

    @NotNull(message = "O valor total é obrigatório")
    @DecimalMin(value = "0.0", inclusive = false, message = "O valor total deve ser maior que zero")
    @Digits(integer = 13, fraction = 2, message = "Formato de valor inválido")
    @Schema(description = "Valor total do lançamento", example = "150.00")
    private BigDecimal valorTotal;

    @DecimalMin(value = "0.0", message = "O valor pago não pode ser negativo")
    @Digits(integer = 13, fraction = 2, message = "Formato de valor inválido")
    @Schema(description = "Valor pago", example = "0.00")
    private BigDecimal valorPago = BigDecimal.ZERO;

    @Schema(description = "ID do cartão de crédito (opcional)")
    private Long idCartao;

    @Schema(description = "ID da conta fixa (opcional)")
    private Long idContaFixa;
}
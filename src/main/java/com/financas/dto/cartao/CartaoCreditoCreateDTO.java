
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

// DTO para criar cartão de crédito
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados para criar um novo cartão de crédito")
public class CartaoCreditoCreateDTO {

    @NotBlank(message = "O nome do cartão é obrigatório")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    @Schema(description = "Nome do cartão", example = "Nubank Ultravioleta")
    private String nome;

    @Schema(description = "Bandeira do cartão", example = "MASTERCARD")
    private BandeiraCartao bandeira;

    @DecimalMin(value = "0.0", inclusive = false, message = "O limite deve ser maior que zero")
    @Digits(integer = 13, fraction = 2, message = "Formato de valor inválido")
    @Schema(description = "Limite total do cartão", example = "5000.00")
    private BigDecimal limiteTotal;

    @Min(value = 1, message = "Dia de vencimento deve ser entre 1 e 31")
    @Max(value = 31, message = "Dia de vencimento deve ser entre 1 e 31")
    @Schema(description = "Dia de vencimento da fatura", example = "10")
    private Integer diaVencimento;

    @Min(value = 1, message = "Melhor dia de compra deve ser entre 1 e 31")
    @Max(value = 31, message = "Melhor dia de compra deve ser entre 1 e 31")
    @Schema(description = "Melhor dia para fazer compras", example = "11")
    private Integer melhorDiaCompra;

    @Size(max = 4, message = "Final do cartão deve ter no máximo 4 caracteres")
    @Pattern(regexp = "\\d{4}", message = "Final do cartão deve conter apenas 4 dígitos")
    @Schema(description = "Últimos 4 dígitos do cartão", example = "1234")
    private String finalCartao;

    @Schema(description = "Se o cartão está ativo", example = "true")
    private Boolean ativo = true;

    @NotNull(message = "A categoria é obrigatória")
    @Schema(description = "ID da categoria", example = "1")
    private Long idCategoria;
}
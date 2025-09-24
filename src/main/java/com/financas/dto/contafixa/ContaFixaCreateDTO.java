package com.financas.dto.contafixa;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// DTO para criar conta fixa
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados para criar uma nova conta fixa")
public class ContaFixaCreateDTO {

    @NotBlank(message = "O nome da conta fixa é obrigatório")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    @Schema(description = "Nome da conta fixa", example = "Energia Elétrica")
    private String nome;

    @DecimalMin(value = "0.0", inclusive = false, message = "O valor estimado deve ser maior que zero")
    @Digits(integer = 13, fraction = 2, message = "Formato de valor inválido")
    @Schema(description = "Valor estimado da conta", example = "150.00")
    private BigDecimal valorEstimado;

    @Min(value = 1, message = "Dia de vencimento deve ser entre 1 e 31")
    @Max(value = 31, message = "Dia de vencimento deve ser entre 1 e 31")
    @Schema(description = "Dia de vencimento da conta", example = "10")
    private Integer diaVencimento;

    @Schema(description = "Se a conta é recorrente mensalmente", example = "true")
    private Boolean recorrente = true;

    @NotNull(message = "A categoria é obrigatória")
    @Schema(description = "ID da categoria", example = "1")
    private Long idCategoria;
}
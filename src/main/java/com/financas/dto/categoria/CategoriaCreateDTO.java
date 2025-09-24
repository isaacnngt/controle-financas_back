package com.financas.dto.categoria;

import com.financas.enums.TipoCategoria;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

// DTO para criar categoria
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados para criar uma nova categoria")
public class CategoriaCreateDTO {

    @NotNull(message = "O tipo da categoria é obrigatório")
    @Schema(description = "Tipo da categoria", example = "DESPESA")
    private TipoCategoria tipo;

    @NotBlank(message = "O nome da categoria é obrigatório")
    @Schema(description = "Nome da categoria", example = "Alimentação")
    private String nome;
}
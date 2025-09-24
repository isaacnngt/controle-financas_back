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

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados para atualizar uma categoria existente")
public class CategoriaUpdateDTO {

    @Schema(description = "Tipo da categoria", example = "DESPESA")
    private TipoCategoria tipo;

    @Schema(description = "Nome da categoria", example = "Alimentação")
    private String nome;
}
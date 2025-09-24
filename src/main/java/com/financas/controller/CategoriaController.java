package com.financas.controller;

import com.financas.dto.categoria.CategoriaCreateDTO;
import com.financas.dto.categoria.CategoriaResponseDTO;
import com.financas.dto.categoria.CategoriaUpdateDTO;
import com.financas.enums.TipoCategoria;
import com.financas.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categorias")
@RequiredArgsConstructor
@Tag(name = "Categorias", description = "Endpoints para gerenciar categorias de receitas e despesas")
public class CategoriaController {

    private final CategoriaService categoriaService;

    @PostMapping
    @Operation(summary = "Criar nova categoria", description = "Cria uma nova categoria de receita ou despesa")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Categoria criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "409", description = "Categoria com o mesmo nome já existe")
    })
    public ResponseEntity<CategoriaResponseDTO> criar(@Valid @RequestBody CategoriaCreateDTO createDTO) {
        CategoriaResponseDTO categoria = categoriaService.criar(createDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(categoria);
    }

    @GetMapping
    @Operation(summary = "Listar todas as categorias", description = "Retorna todas as categorias ordenadas por nome")
    @ApiResponse(responseCode = "200", description = "Lista de categorias retornada com sucesso")
    public ResponseEntity<List<CategoriaResponseDTO>> listarTodas() {
        List<CategoriaResponseDTO> categorias = categoriaService.listarTodas();
        return ResponseEntity.ok(categorias);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar categoria por ID", description = "Retorna uma categoria específica pelo seu ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categoria encontrada"),
            @ApiResponse(responseCode = "404", description = "Categoria não encontrada")
    })
    public ResponseEntity<CategoriaResponseDTO> buscarPorId(
            @Parameter(description = "ID da categoria", example = "1")
            @PathVariable Long id) {
        CategoriaResponseDTO categoria = categoriaService.buscarPorId(id);
        return ResponseEntity.ok(categoria);
    }

    @GetMapping("/tipo/{tipo}")
    @Operation(summary = "Listar categorias por tipo", description = "Retorna categorias filtradas por tipo (RECEITA ou DESPESA)")
    @ApiResponse(responseCode = "200", description = "Lista de categorias filtrada retornada com sucesso")
    public ResponseEntity<List<CategoriaResponseDTO>> listarPorTipo(
            @Parameter(description = "Tipo da categoria", example = "DESPESA")
            @PathVariable TipoCategoria tipo) {
        List<CategoriaResponseDTO> categorias = categoriaService.listarPorTipo(tipo);
        return ResponseEntity.ok(categorias);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar categoria", description = "Atualiza uma categoria existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categoria atualizada com sucesso"),
            @ApiResponse(responseCode = "404", description = "Categoria não encontrada"),
            @ApiResponse(responseCode = "409", description = "Nome já utilizado por outra categoria")
    })
    public ResponseEntity<CategoriaResponseDTO> atualizar(
            @Parameter(description = "ID da categoria", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody CategoriaUpdateDTO updateDTO) {
        CategoriaResponseDTO categoria = categoriaService.atualizar(id, updateDTO);
        return ResponseEntity.ok(categoria);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir categoria", description = "Exclui uma categoria do sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Categoria excluída com sucesso"),
            @ApiResponse(responseCode = "404", description = "Categoria não encontrada")
    })
    public ResponseEntity<Void> excluir(
            @Parameter(description = "ID da categoria", example = "1")
            @PathVariable Long id) {
        categoriaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
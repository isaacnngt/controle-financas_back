package com.financas.controller;

import com.financas.dto.cartao.CartaoCreditoCreateDTO;
import com.financas.dto.cartao.CartaoCreditoResponseDTO;
import com.financas.dto.cartao.CartaoCreditoUpdateDTO;
import com.financas.enums.BandeiraCartao;
import com.financas.service.CartaoCreditoService;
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
@RequestMapping("/cartoes")
@RequiredArgsConstructor
@Tag(name = "Cartões de Crédito", description = "Endpoints para gerenciar cartões de crédito")
public class CartaoCreditoController {

    private final CartaoCreditoService cartaoCreditoService;

    @PostMapping
    @Operation(summary = "Criar novo cartão de crédito", description = "Cria um novo cartão de crédito no sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cartão criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "409", description = "Cartão com o mesmo nome já existe")
    })
    public ResponseEntity<CartaoCreditoResponseDTO> criar(@Valid @RequestBody CartaoCreditoCreateDTO createDTO) {
        CartaoCreditoResponseDTO cartao = cartaoCreditoService.criar(createDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(cartao);
    }

    @GetMapping
    @Operation(summary = "Listar todos os cartões", description = "Retorna todos os cartões de crédito ordenados por nome")
    @ApiResponse(responseCode = "200", description = "Lista de cartões retornada com sucesso")
    public ResponseEntity<List<CartaoCreditoResponseDTO>> listarTodos() {
        List<CartaoCreditoResponseDTO> cartoes = cartaoCreditoService.listarTodos();
        return ResponseEntity.ok(cartoes);
    }

    @GetMapping("/ativos")
    @Operation(summary = "Listar cartões ativos", description = "Retorna apenas os cartões de crédito ativos")
    @ApiResponse(responseCode = "200", description = "Lista de cartões ativos retornada com sucesso")
    public ResponseEntity<List<CartaoCreditoResponseDTO>> listarAtivos() {
        List<CartaoCreditoResponseDTO> cartoes = cartaoCreditoService.listarAtivos();
        return ResponseEntity.ok(cartoes);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar cartão por ID", description = "Retorna um cartão de crédito específico pelo seu ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cartão encontrado"),
            @ApiResponse(responseCode = "404", description = "Cartão não encontrado")
    })
    public ResponseEntity<CartaoCreditoResponseDTO> buscarPorId(
            @Parameter(description = "ID do cartão", example = "1")
            @PathVariable Long id) {
        CartaoCreditoResponseDTO cartao = cartaoCreditoService.buscarPorId(id);
        return ResponseEntity.ok(cartao);
    }

    @GetMapping("/bandeira/{bandeira}")
    @Operation(summary = "Listar cartões por bandeira", description = "Retorna cartões filtrados por bandeira")
    @ApiResponse(responseCode = "200", description = "Lista de cartões filtrada retornada com sucesso")
    public ResponseEntity<List<CartaoCreditoResponseDTO>> listarPorBandeira(
            @Parameter(description = "Bandeira do cartão", example = "MASTERCARD")
            @PathVariable BandeiraCartao bandeira) {
        List<CartaoCreditoResponseDTO> cartoes = cartaoCreditoService.listarPorBandeira(bandeira);
        return ResponseEntity.ok(cartoes);
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar cartões por nome", description = "Busca cartões que contenham o texto fornecido no nome")
    @ApiResponse(responseCode = "200", description = "Lista de cartões encontrados")
    public ResponseEntity<List<CartaoCreditoResponseDTO>> buscarPorNome(
            @Parameter(description = "Nome ou parte do nome do cartão", example = "Nubank")
            @RequestParam String nome) {
        List<CartaoCreditoResponseDTO> cartoes = cartaoCreditoService.buscarPorNome(nome);
        return ResponseEntity.ok(cartoes);
    }

    @GetMapping("/vencimento/{dia}")
    @Operation(summary = "Listar cartões por dia de vencimento", description = "Retorna cartões ativos com o dia de vencimento especificado")
    @ApiResponse(responseCode = "200", description = "Lista de cartões com vencimento no dia especificado")
    public ResponseEntity<List<CartaoCreditoResponseDTO>> listarPorDiaVencimento(
            @Parameter(description = "Dia de vencimento (1-31)", example = "10")
            @PathVariable Integer dia) {
        List<CartaoCreditoResponseDTO> cartoes = cartaoCreditoService.listarPorDiaVencimento(dia);
        return ResponseEntity.ok(cartoes);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar cartão", description = "Atualiza um cartão de crédito existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cartão atualizado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Cartão não encontrado"),
            @ApiResponse(responseCode = "409", description = "Nome já utilizado por outro cartão")
    })
    public ResponseEntity<CartaoCreditoResponseDTO> atualizar(
            @Parameter(description = "ID do cartão", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody CartaoCreditoUpdateDTO updateDTO) {
        CartaoCreditoResponseDTO cartao = cartaoCreditoService.atualizar(id, updateDTO);
        return ResponseEntity.ok(cartao);
    }

    @PatchMapping("/{id}/inativar")
    @Operation(summary = "Inativar cartão", description = "Marca um cartão como inativo sem excluí-lo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cartão inativado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Cartão não encontrado")
    })
    public ResponseEntity<CartaoCreditoResponseDTO> inativar(
            @Parameter(description = "ID do cartão", example = "1")
            @PathVariable Long id) {
        CartaoCreditoResponseDTO cartao = cartaoCreditoService.inativar(id);
        return ResponseEntity.ok(cartao);
    }

    @PatchMapping("/{id}/ativar")
    @Operation(summary = "Ativar cartão", description = "Marca um cartão como ativo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cartão ativado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Cartão não encontrado")
    })
    public ResponseEntity<CartaoCreditoResponseDTO> ativar(
            @Parameter(description = "ID do cartão", example = "1")
            @PathVariable Long id) {
        CartaoCreditoResponseDTO cartao = cartaoCreditoService.ativar(id);
        return ResponseEntity.ok(cartao);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir cartão", description = "Exclui definitivamente um cartão do sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Cartão excluído com sucesso"),
            @ApiResponse(responseCode = "404", description = "Cartão não encontrado")
    })
    public ResponseEntity<Void> excluir(
            @Parameter(description = "ID do cartão", example = "1")
            @PathVariable Long id) {
        cartaoCreditoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
package com.financas.controller;

import com.financas.dto.contafixa.ContaFixaCreateDTO;
import com.financas.dto.contafixa.ContaFixaResponseDTO;
import com.financas.dto.contafixa.ContaFixaResumoDTO;
import com.financas.dto.contafixa.ContaFixaUpdateDTO;
import com.financas.service.ContaFixaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/contas-fixas")
@RequiredArgsConstructor
@Tag(name = "Contas Fixas", description = "Endpoints para gerenciar contas fixas (água, luz, internet, etc.)")
public class ContaFixaController {

    private final ContaFixaService contaFixaService;

    @PostMapping
    @Operation(summary = "Criar nova conta fixa", description = "Cria uma nova conta fixa no sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Conta fixa criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "409", description = "Conta fixa com o mesmo nome já existe")
    })
    public ResponseEntity<ContaFixaResponseDTO> criar(@Valid @RequestBody ContaFixaCreateDTO createDTO) {
        ContaFixaResponseDTO contaFixa = contaFixaService.criar(createDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(contaFixa);
    }

    @GetMapping
    @Operation(summary = "Listar todas as contas fixas", description = "Retorna todas as contas fixas ordenadas por nome")
    @ApiResponse(responseCode = "200", description = "Lista de contas fixas retornada com sucesso")
    public ResponseEntity<List<ContaFixaResponseDTO>> listarTodas() {
        List<ContaFixaResponseDTO> contasFixas = contaFixaService.listarTodas();
        return ResponseEntity.ok(contasFixas);
    }

    @GetMapping("/recorrentes")
    @Operation(summary = "Listar contas fixas recorrentes", description = "Retorna apenas as contas fixas que são recorrentes mensalmente")
    @ApiResponse(responseCode = "200", description = "Lista de contas fixas recorrentes retornada com sucesso")
    public ResponseEntity<List<ContaFixaResponseDTO>> listarRecorrentes() {
        List<ContaFixaResponseDTO> contasFixas = contaFixaService.listarRecorrentes();
        return ResponseEntity.ok(contasFixas);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar conta fixa por ID", description = "Retorna uma conta fixa específica pelo seu ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Conta fixa encontrada"),
            @ApiResponse(responseCode = "404", description = "Conta fixa não encontrada")
    })
    public ResponseEntity<ContaFixaResponseDTO> buscarPorId(
            @Parameter(description = "ID da conta fixa", example = "1")
            @PathVariable Long id) {
        ContaFixaResponseDTO contaFixa = contaFixaService.buscarPorId(id);
        return ResponseEntity.ok(contaFixa);
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar contas fixas por nome", description = "Busca contas fixas que contenham o texto fornecido no nome")
    @ApiResponse(responseCode = "200", description = "Lista de contas fixas encontradas")
    public ResponseEntity<List<ContaFixaResponseDTO>> buscarPorNome(
            @Parameter(description = "Nome ou parte do nome da conta", example = "Energia")
            @RequestParam String nome) {
        List<ContaFixaResponseDTO> contasFixas = contaFixaService.buscarPorNome(nome);
        return ResponseEntity.ok(contasFixas);
    }

    @GetMapping("/vencimento/{dia}")
    @Operation(summary = "Listar contas por dia de vencimento", description = "Retorna contas fixas recorrentes com o dia de vencimento especificado")
    @ApiResponse(responseCode = "200", description = "Lista de contas fixas com vencimento no dia especificado")
    public ResponseEntity<List<ContaFixaResponseDTO>> listarPorDiaVencimento(
            @Parameter(description = "Dia de vencimento (1-31)", example = "10")
            @PathVariable @Min(1) @Max(31) Integer dia) {
        List<ContaFixaResponseDTO> contasFixas = contaFixaService.listarPorDiaVencimento(dia);
        return ResponseEntity.ok(contasFixas);
    }

    @GetMapping("/vencimento/periodo")
    @Operation(summary = "Listar contas por período de vencimento", description = "Retorna contas fixas que vencem no período especificado")
    @ApiResponse(responseCode = "200", description = "Lista de contas fixas que vencem no período")
    public ResponseEntity<List<ContaFixaResponseDTO>> listarPorPeriodoVencimento(
            @Parameter(description = "Dia inicial do período (1-31)", example = "1")
            @RequestParam @Min(1) @Max(31) Integer diaInicio,
            @Parameter(description = "Dia final do período (1-31)", example = "15")
            @RequestParam @Min(1) @Max(31) Integer diaFim) {
        List<ContaFixaResponseDTO> contasFixas = contaFixaService.listarPorPeriodoVencimento(diaInicio, diaFim);
        return ResponseEntity.ok(contasFixas);
    }

    @GetMapping("/valor/faixa")
    @Operation(summary = "Listar contas por faixa de valor", description = "Retorna contas fixas dentro da faixa de valores especificada")
    @ApiResponse(responseCode = "200", description = "Lista de contas fixas na faixa de valores")
    public ResponseEntity<List<ContaFixaResponseDTO>> listarPorFaixaValor(
            @Parameter(description = "Valor mínimo", example = "50.00")
            @RequestParam @DecimalMin("0.01") BigDecimal valorMinimo,
            @Parameter(description = "Valor máximo", example = "500.00")
            @RequestParam @DecimalMin("0.01") BigDecimal valorMaximo) {
        List<ContaFixaResponseDTO> contasFixas = contaFixaService.listarPorFaixaValor(valorMinimo, valorMaximo);
        return ResponseEntity.ok(contasFixas);
    }

    @GetMapping("/valor/maiores-que/{valor}")
    @Operation(summary = "Listar contas com valor maior que", description = "Retorna contas fixas com valor igual ou maior que o especificado")
    @ApiResponse(responseCode = "200", description = "Lista de contas fixas ordenadas por valor descendente")
    public ResponseEntity<List<ContaFixaResponseDTO>> listarContasMaiores(
            @Parameter(description = "Valor mínimo", example = "100.00")
            @PathVariable @DecimalMin("0.01") BigDecimal valor) {
        List<ContaFixaResponseDTO> contasFixas = contaFixaService.listarContasMaiores(valor);
        return ResponseEntity.ok(contasFixas);
    }

    @GetMapping("/resumo-mensal")
    @Operation(summary = "Obter resumo mensal", description = "Retorna um resumo completo das contas fixas para o mês atual")
    @ApiResponse(responseCode = "200", description = "Resumo mensal das contas fixas")
    public ResponseEntity<ContaFixaResumoDTO> obterResumoMensal() {
        ContaFixaResumoDTO resumo = contaFixaService.obterResumoMensal();
        return ResponseEntity.ok(resumo);
    }

    @GetMapping("/despesas/por-valor")
    @Operation(summary = "Listar despesas por valor", description = "Retorna contas fixas de despesa ordenadas por valor descendente")
    @ApiResponse(responseCode = "200", description = "Lista de contas fixas de despesa ordenadas por valor")
    public ResponseEntity<List<ContaFixaResponseDTO>> listarContasDespesasPorValor() {
        List<ContaFixaResponseDTO> contasFixas = contaFixaService.listarContasDespesasPorValor();
        return ResponseEntity.ok(contasFixas);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar conta fixa", description = "Atualiza uma conta fixa existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Conta fixa atualizada com sucesso"),
            @ApiResponse(responseCode = "404", description = "Conta fixa não encontrada"),
            @ApiResponse(responseCode = "409", description = "Nome já utilizado por outra conta fixa")
    })
    public ResponseEntity<ContaFixaResponseDTO> atualizar(
            @Parameter(description = "ID da conta fixa", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody ContaFixaUpdateDTO updateDTO) {
        ContaFixaResponseDTO contaFixa = contaFixaService.atualizar(id, updateDTO);
        return ResponseEntity.ok(contaFixa);
    }

    @PatchMapping("/{id}/recorrencia")
    @Operation(summary = "Alterar recorrência", description = "Altera se a conta fixa é recorrente ou não")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Recorrência alterada com sucesso"),
            @ApiResponse(responseCode = "404", description = "Conta fixa não encontrada")
    })
    public ResponseEntity<ContaFixaResponseDTO> alterarRecorrencia(
            @Parameter(description = "ID da conta fixa", example = "1")
            @PathVariable Long id,
            @Parameter(description = "Se a conta é recorrente", example = "true")
            @RequestParam Boolean recorrente) {
        ContaFixaResponseDTO contaFixa = contaFixaService.alterarRecorrencia(id, recorrente);
        return ResponseEntity.ok(contaFixa);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir conta fixa", description = "Exclui definitivamente uma conta fixa do sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Conta fixa excluída com sucesso"),
            @ApiResponse(responseCode = "404", description = "Conta fixa não encontrada")
    })
    public ResponseEntity<Void> excluir(
            @Parameter(description = "ID da conta fixa", example = "1")
            @PathVariable Long id) {
        contaFixaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
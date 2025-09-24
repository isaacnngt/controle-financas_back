package com.financas.controller;

import com.financas.dto.lancamento.LancamentoCreateDTO;
import com.financas.dto.lancamento.LancamentoResponseDTO;
import com.financas.dto.lancamento.LancamentoUpdateDTO;
import com.financas.dto.lancamento.ResumoMensalDTO;
import com.financas.service.LancamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/lancamentos")
@RequiredArgsConstructor
@Tag(name = "Lançamentos", description = "Endpoints para gerenciar lançamentos financeiros")
public class LancamentoController {

    private final LancamentoService lancamentoService;

    // ============= CRUD BÁSICO =============

    @PostMapping
    @Operation(summary = "Criar novo lançamento", description = "Cria um novo lançamento financeiro no sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Lançamento criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Categoria, cartão ou conta fixa não encontrados")
    })
    public ResponseEntity<LancamentoResponseDTO> criar(@Valid @RequestBody LancamentoCreateDTO createDTO) {
        LancamentoResponseDTO lancamento = lancamentoService.criar(createDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(lancamento);
    }

    @GetMapping
    @Operation(summary = "Listar todos os lançamentos", description = "Retorna todos os lançamentos do sistema")
    @ApiResponse(responseCode = "200", description = "Lista de lançamentos retornada com sucesso")
    public ResponseEntity<List<LancamentoResponseDTO>> listarTodos() {
        List<LancamentoResponseDTO> lancamentos = lancamentoService.listarTodos();
        return ResponseEntity.ok(lancamentos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar lançamento por ID", description = "Retorna um lançamento específico pelo seu ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lançamento encontrado"),
            @ApiResponse(responseCode = "404", description = "Lançamento não encontrado")
    })
    public ResponseEntity<LancamentoResponseDTO> buscarPorId(
            @Parameter(description = "ID do lançamento", example = "1")
            @PathVariable Long id) {
        LancamentoResponseDTO lancamento = lancamentoService.buscarPorId(id);
        return ResponseEntity.ok(lancamento);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar lançamento", description = "Atualiza um lançamento existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lançamento atualizado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Lançamento não encontrado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    public ResponseEntity<LancamentoResponseDTO> atualizar(
            @Parameter(description = "ID do lançamento", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody LancamentoUpdateDTO updateDTO) {
        LancamentoResponseDTO lancamento = lancamentoService.atualizar(id, updateDTO);
        return ResponseEntity.ok(lancamento);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir lançamento", description = "Exclui definitivamente um lançamento do sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Lançamento excluído com sucesso"),
            @ApiResponse(responseCode = "404", description = "Lançamento não encontrado")
    })
    public ResponseEntity<Void> excluir(
            @Parameter(description = "ID do lançamento", example = "1")
            @PathVariable Long id) {
        lancamentoService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    // ============= ENDPOINTS ESPECIAIS SOLICITADOS =============

    @GetMapping("/mes/{mesAno}")
    @Operation(
            summary = "🎯 Buscar lançamentos por mês",
            description = "Retorna todos os lançamentos de um mês específico (MM/yyyy)"
    )
    @ApiResponse(responseCode = "200", description = "Lista de lançamentos do mês retornada com sucesso")
    public ResponseEntity<List<LancamentoResponseDTO>> buscarPorMes(
            @Parameter(description = "Mês e ano no formato MM/yyyy", example = "09/2024")
            @PathVariable
            @Pattern(regexp = "^(0[1-9]|1[0-2])/\\d{4}$", message = "Formato de mês/ano inválido. Use MM/yyyy")
            String mesAno) {
        List<LancamentoResponseDTO> lancamentos = lancamentoService.buscarPorMes(mesAno);
        return ResponseEntity.ok(lancamentos);
    }

    @GetMapping("/divida-total/{mesAno}")
    @Operation(
            summary = "💰 Calcular dívida total mensal",
            description = "Calcula o valor total em dívida (não pago) de um mês específico"
    )
    @ApiResponse(responseCode = "200", description = "Dívida total calculada com sucesso")
    public ResponseEntity<BigDecimal> calcularDividaTotalMes(
            @Parameter(description = "Mês e ano no formato MM/yyyy", example = "09/2024")
            @PathVariable
            @Pattern(regexp = "^(0[1-9]|1[0-2])/\\d{4}$", message = "Formato de mês/ano inválido. Use MM/yyyy")
            String mesAno) {
        BigDecimal dividaTotal = lancamentoService.calcularDividaTotalMes(mesAno);
        return ResponseEntity.ok(dividaTotal);
    }

    @GetMapping("/pagos/{mesAno}")
    @Operation(
            summary = "✅ Listar lançamentos pagos do mês",
            description = "Retorna todos os lançamentos que foram pagos em um mês específico"
    )
    @ApiResponse(responseCode = "200", description = "Lista de lançamentos pagos retornada com sucesso")
    public ResponseEntity<List<LancamentoResponseDTO>> listarPagosMes(
            @Parameter(description = "Mês e ano no formato MM/yyyy", example = "09/2024")
            @PathVariable
            @Pattern(regexp = "^(0[1-9]|1[0-2])/\\d{4}$", message = "Formato de mês/ano inválido. Use MM/yyyy")
            String mesAno) {
        List<LancamentoResponseDTO> lancamentosPagos = lancamentoService.listarPagosMes(mesAno);
        return ResponseEntity.ok(lancamentosPagos);
    }

    // ============= ENDPOINTS COMPLEMENTARES =============

    @GetMapping("/pendentes/{mesAno}")
    @Operation(summary = "⏳ Listar lançamentos pendentes do mês", description = "Retorna todos os lançamentos não pagos de um mês específico")
    @ApiResponse(responseCode = "200", description = "Lista de lançamentos pendentes retornada com sucesso")
    public ResponseEntity<List<LancamentoResponseDTO>> listarPendentesMes(
            @Parameter(description = "Mês e ano no formato MM/yyyy", example = "09/2024")
            @PathVariable
            @Pattern(regexp = "^(0[1-9]|1[0-2])/\\d{4}$", message = "Formato de mês/ano inválido. Use MM/yyyy")
            String mesAno) {
        List<LancamentoResponseDTO> lancamentosPendentes = lancamentoService.listarPendentesMes(mesAno);
        return ResponseEntity.ok(lancamentosPendentes);
    }

    @GetMapping("/resumo-mensal/{mesAno}")
    @Operation(
            summary = "📊 Resumo mensal completo",
            description = "Retorna um resumo detalhado de todos os lançamentos do mês com estatísticas e análises"
    )
    @ApiResponse(responseCode = "200", description = "Resumo mensal gerado com sucesso")
    public ResponseEntity<ResumoMensalDTO> obterResumoMensal(
            @Parameter(description = "Mês e ano no formato MM/yyyy", example = "09/2024")
            @PathVariable
            @Pattern(regexp = "^(0[1-9]|1[0-2])/\\d{4}$", message = "Formato de mês/ano inválido. Use MM/yyyy")
            String mesAno) {
        ResumoMensalDTO resumo = lancamentoService.obterResumoMensal(mesAno);
        return ResponseEntity.ok(resumo);
    }

    @PatchMapping("/{id}/marcar-pago")
    @Operation(summary = "✅ Marcar como pago", description = "Marca um lançamento como pago com o valor informado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lançamento marcado como pago com sucesso"),
            @ApiResponse(responseCode = "404", description = "Lançamento não encontrado")
    })
    public ResponseEntity<LancamentoResponseDTO> marcarComoPago(
            @Parameter(description = "ID do lançamento", example = "1")
            @PathVariable Long id,
            @Parameter(description = "Valor pago", example = "150.00")
            @RequestParam(required = false) @DecimalMin("0.01") BigDecimal valorPago) {
        LancamentoResponseDTO lancamento = lancamentoService.marcarComoPago(id, valorPago);
        return ResponseEntity.ok(lancamento);
    }

    @GetMapping("/meses-disponiveis")
    @Operation(summary = "📅 Listar meses disponíveis", description = "Retorna todos os meses/anos que possuem lançamentos")
    @ApiResponse(responseCode = "200", description = "Lista de meses disponíveis retornada com sucesso")
    public ResponseEntity<List<String>> listarMesesDisponiveis() {
        List<String> meses = lancamentoService.listarMesesDisponiveis();
        return ResponseEntity.ok(meses);
    }

    @GetMapping("/buscar")
    @Operation(summary = "🔍 Buscar por descrição", description = "Busca lançamentos que contenham o texto fornecido na descrição")
    @ApiResponse(responseCode = "200", description = "Lista de lançamentos encontrados")
    public ResponseEntity<List<LancamentoResponseDTO>> buscarPorDescricao(
            @Parameter(description = "Texto a ser buscado na descrição", example = "supermercado")
            @RequestParam String descricao) {
        List<LancamentoResponseDTO> lancamentos = lancamentoService.buscarPorDescricao(descricao);
        return ResponseEntity.ok(lancamentos);
    }

    @GetMapping("/vencendo-hoje")
    @Operation(summary = "⚠️ Lançamentos vencendo hoje", description = "Retorna todos os lançamentos que vencem hoje e não foram pagos")
    @ApiResponse(responseCode = "200", description = "Lista de lançamentos que vencem hoje")
    public ResponseEntity<List<LancamentoResponseDTO>> listarVencendoHoje() {
        List<LancamentoResponseDTO> lancamentos = lancamentoService.listarVencendoHoje();
        return ResponseEntity.ok(lancamentos);
    }

    @GetMapping("/vencidos")
    @Operation(summary = "🚨 Lançamentos vencidos", description = "Retorna todos os lançamentos vencidos que não foram pagos")
    @ApiResponse(responseCode = "200", description = "Lista de lançamentos vencidos")
    public ResponseEntity<List<LancamentoResponseDTO>> listarVencidos() {
        List<LancamentoResponseDTO> lancamentos = lancamentoService.listarVencidos();
        return ResponseEntity.ok(lancamentos);
    }
}